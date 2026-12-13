package com.cinema.auth.entity.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class LoginDTO {
    @NotBlank @Size(max = 64) private String username;
    @NotBlank @Size(min = 6, max = 64) private String password;
    private String captchaKey;
    private String captcha;
    private String phone;
}
