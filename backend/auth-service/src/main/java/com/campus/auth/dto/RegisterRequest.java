package com.campus.auth.dto;

import jakarta.validation.constraints.NotBlank;

public class RegisterRequest {
    private String email;
    private String phone;
    @NotBlank
    private String password;
    @NotBlank
    private String nickname;
    @NotBlank
    private String verificationCode;

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getVerificationCode() { return verificationCode; }
    public void setVerificationCode(String verificationCode) { this.verificationCode = verificationCode; }
}
