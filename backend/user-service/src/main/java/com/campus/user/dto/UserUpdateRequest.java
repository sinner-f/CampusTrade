package com.campus.user.dto;

public class UserUpdateRequest {
    private String nickname;
    private String avatar;
    private String contact;

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getAvatar() { return avatar; }
    public void setAvatar(String avatar) { this.avatar = avatar; }
    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }
}
