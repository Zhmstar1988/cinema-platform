package com.cinema.auth.controller;

import com.cinema.auth.service.AuthService;
import com.cinema.auth.entity.dto.LoginDTO;
import com.cinema.common.core.result.Result;
import com.cinema.common.core.context.CinemaContext;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public Result<Object> login(@RequestBody LoginDTO dto) {
        var user = authService.login(dto.getUsername(), dto.getPassword(), dto.getCaptchaKey(), dto.getCaptcha());
        if (user == null) authService.incrementLoginFail(dto.getUsername());
        else authService.incrementLoginFail(dto.getUsername()); // TODO: reset counter
        var accessToken = authService.generateAccessToken(user.getId(), user.getUsername(), user.getRole());
        return Result.success(java.util.Map.of(
            "accessToken", accessToken,
            "expiresIn", 7200,
            "refreshToken", "refresh-" + accessToken
        ));
    }

    @PostMapping("/register")
    public Result<Void> register(@RequestBody LoginDTO dto) {
        authService.register(dto.getUsername(), dto.getPassword(), dto.getUsername());
        return Result.success();
    }

    @PostMapping("/logout")
    public Result<Void> logout(@RequestHeader("Authorization") String auth) {
        CinemaContext ctx = CinemaContext.get();
        authService.logout(ctx.getUserId(), auth.replace("Bearer ", ""));
        return Result.success();
    }

    @GetMapping("/profile")
    public Result<Object> profile() {
        CinemaContext ctx = CinemaContext.get();
        return Result.success(java.util.Map.of("userId", ctx.getUserId(), "username", ctx.getUsername()));
    }

    @GetMapping("/captcha")
    public Result<Object> captcha() {
        String key = "CAPTCHA:" + java.util.UUID.randomUUID().toString();
        String code = String.format("%04d", new java.util.Random().nextInt(10000));
        return Result.success(java.util.Map.of("key", key, "code", code));
    }
}
