package com.example.dingcan.model;

import java.io.Serializable;

/**
 * 用户信息实体类
 */
public class UserProfile implements Serializable {
    private long id;
    private String userId;
    private String nickname;
    private String phone;
    private String avatarResId;
    private String defaultAddress;

    public UserProfile() {}

    public UserProfile(long id, String userId, String nickname, String phone,
                       String avatarResId, String defaultAddress) {
        this.id = id;
        this.userId = userId;
        this.nickname = nickname;
        this.phone = phone;
        this.avatarResId = avatarResId;
        this.defaultAddress = defaultAddress;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvatarResId() { return avatarResId; }
    public void setAvatarResId(String avatarResId) { this.avatarResId = avatarResId; }

    public String getDefaultAddress() { return defaultAddress; }
    public void setDefaultAddress(String defaultAddress) { this.defaultAddress = defaultAddress; }
}
