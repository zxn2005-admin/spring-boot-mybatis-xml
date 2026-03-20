package com.neo.dto;

import com.neo.enums.UserSexEnum;

public class UserUpdateRequest {
    
    private Long id;
    
    private String userName;
    
    private String passWord;
    
    private UserSexEnum userSex;
    
    private String nickName;
    
    private String avatar;
    
    private Integer status;
    
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
    }
    
    public String getPassWord() {
        return passWord;
    }
    
    public void setPassWord(String passWord) {
        this.passWord = passWord;
    }
    
    public UserSexEnum getUserSex() {
        return userSex;
    }
    
    public void setUserSex(UserSexEnum userSex) {
        this.userSex = userSex;
    }
    
    public String getNickName() {
        return nickName;
    }
    
    public void setNickName(String nickName) {
        this.nickName = nickName;
    }
    
    public String getAvatar() {
        return avatar;
    }
    
    public void setAvatar(String avatar) {
        this.avatar = avatar;
    }
    
    public Integer getStatus() {
        return status;
    }
    
    public void setStatus(Integer status) {
        this.status = status;
    }
}
