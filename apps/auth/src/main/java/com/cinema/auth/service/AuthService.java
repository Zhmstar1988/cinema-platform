package com.cinema.auth.service;

import com.cinema.auth.entity.do.SysUserDO;

public interface AuthService {
    SysUserDO login(String username, String password, String captchaKey, String captcha);
    String generateAccessToken(Long userId, String username, String role);
    void register(String username, String password, String phone);
    void logout(Long userId, String token);
    String refreshToken(String refreshToken);
    void incrementLoginFail(String username);
    boolean isLocked(String username);
}
