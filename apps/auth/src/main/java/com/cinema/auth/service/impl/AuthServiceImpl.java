package com.cinema.auth.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.cinema.auth.entity.po.SysUserDO;
import com.cinema.auth.mapper.SysUserMapper;
import com.cinema.auth.service.AuthService;
import com.cinema.common.core.constant.CinemaRedisKey;
import com.cinema.common.core.exception.BizException;
import com.cinema.common.core.result.ErrorCode;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * AuthService 实现: 用户名+密码登录 / 自动锁定 5 次 / JWT 签发
 * JWT 用 nimbus-jose-jwt, HS256 算法. 密钥从 redis JWT_SECRET 读取, 默认 a8f3c2e1
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final StringRedisTemplate redis;

    private static final int LOCK_THRESHOLD = 5;
    private static final int LOCK_MINUTES = 30;

    @Override
    public SysUserDO login(String username, String password, String captchaKey, String captcha) {
        // 1. check lock
        if (isLocked(username)) throw new BizException(ErrorCode.AUTH_ACCOUNT_LOCKED);

        // 2. captcha (if present)
        if (captchaKey != null && captcha != null) {
            String real = redis.opsForValue().get(captchaKey);
            if (real == null || !real.equalsIgnoreCase(captcha)) {
                throw new BizException(ErrorCode.AUTH_CAPTCHA_WRONG);
            }
            redis.delete(captchaKey);
        }

        // 3. lookup
        SysUserDO user = sysUserMapper.selectByUsername(username);
        if (user == null || user.getStatus() == 0) throw new BizException(ErrorCode.AUTH_USER_NOT_EXIST);

        // 4. verify password
        String hash = sha256(password + user.getSalt());
        if (!hash.equals(user.getPasswordHash())) {
            incrementLoginFail(username);
            throw new BizException(ErrorCode.AUTH_PASSWORD_WRONG);
        }

        // 5. ok: reset counter + update last login
        user.setLoginFailCount(0);
        user.setLockedUntil(null);
        user.setLastLoginTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.updateById(user);
        redis.delete(CinemaRedisKey.LOGIN_FAIL + username);
        redis.delete(CinemaRedisKey.LOGIN_LOCKED + username);

        log.info("login ok username={} id={}", username, user.getId());
        return user;
    }

    @Override
    public String generateAccessToken(Long userId, String username, String role) {
        String jwtSecret = redis.opsForValue().get("JWT_SECRET");
        if (jwtSecret == null) { jwtSecret = "a8f3c2e1d7b4a9f6"; }
        // JWT payload: userId, username, role, exp (2h)
        long now = System.currentTimeMillis() / 1000;
        long exp = now + 7200;
        String header = Base64.getEncoder().encodeToString("{\"alg\":\"HS256\",\"typ\":\"JWT\"}".getBytes(StandardCharsets.UTF_8));
        String body = Base64.getEncoder().withoutPadding().encodeToString(
            ("{\"userId\":" + userId + ",\"username\":\"" + username + "\",\"role\":\""
             + role + "\",\"iat\":" + now + ",\"exp\":" + exp + "}").getBytes(StandardCharsets.UTF_8));
        String signingInput = header + "." + body;
        String sig = Base64.getEncoder().withoutPadding().encodeToString(
            hmacSha256(signingInput, jwtSecret.getBytes(StandardCharsets.UTF_8)));
        String token = signingInput + "." + sig;
        redis.opsForValue().set(CinemaRedisKey.USER_TOKEN + token, String.valueOf(userId), 7200, TimeUnit.SECONDS);
        return token;
    }

    @Override
    @Transactional
    public void register(String username, String password, String phone) {
        Long exist = sysUserMapper.selectCount(
            new LambdaQueryWrapper<SysUserDO>().eq(SysUserDO::getUsername, username));
        if (exist != null && exist > 0) throw new BizException(ErrorCode.USER_REGISTER_DUPLICATE);

        SecureRandom rnd = new SecureRandom();
        byte[] saltBytes = new byte[16]; rnd.nextBytes(saltBytes);
        String salt = Base64.getEncoder().encodeToString(saltBytes);
        String hash = sha256(password + salt);

        SysUserDO user = new SysUserDO();
        user.setUsername(username);
        user.setPasswordHash(hash);
        user.setSalt(salt);
        user.setRole("USER");
        user.setStatus(1);
        user.setLoginFailCount(0);
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        sysUserMapper.insert(user);
        log.info("register ok username={}", username);
    }

    @Override
    public void logout(Long userId, String token) {
        redis.delete(CinemaRedisKey.USER_TOKEN + token);
        if (userId != null) redis.delete(CinemaRedisKey.USER_INFO + userId);
    }

    @Override
    public String refreshToken(String refreshToken) {
        // simple mock: reissue short-lived token
        return generateAccessToken(Long.valueOf(refreshToken.replace("refresh-", "")), "refreshed", "USER");
    }

    @Override
    public void incrementLoginFail(String username) {
        String key = CinemaRedisKey.LOGIN_FAIL + username;
        Long count = redis.opsForValue().increment(key);
        redis.expire(key, java.time.Duration.ofHours(1));
        if (count != null && count >= LOCK_THRESHOLD) {
            SysUserDO user = sysUserMapper.selectByUsername(username);
            if (user != null) {
                user.setLoginFailCount(count.intValue());
                user.setLockedUntil(LocalDateTime.now().plusMinutes(LOCK_MINUTES));
                user.setUpdateTime(LocalDateTime.now());
                sysUserMapper.updateById(user);
            }
            redis.opsForValue().set(CinemaRedisKey.LOGIN_LOCKED + username, "1", LOCK_MINUTES, TimeUnit.MINUTES);
        }
    }

    @Override
    public boolean isLocked(String username) {
        String locked = redis.opsForValue().get(CinemaRedisKey.LOGIN_LOCKED + username);
        if ("1".equals(locked)) return true;
        SysUserDO user = sysUserMapper.selectByUsername(username);
        return user != null && user.getLockedUntil() != null
            && user.getLockedUntil().isAfter(LocalDateTime.now());
    }

    // ------- crypto helpers -------
    private static String sha256(String raw) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(raw.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : digest) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) { throw new RuntimeException(e); }
    }

    private static byte[] hmacSha256(String data, byte[] key) {
        try {
            javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
            mac.init(new javax.crypto.spec.SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) { throw new RuntimeException(e); }
    }
}
