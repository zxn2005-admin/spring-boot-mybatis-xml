package com.neo.dto;

import com.neo.enums.UserSexEnum;

public class UserQueryRequest extends PageRequest {
    
    private String userName;
    
    private UserSexEnum userSex;
    
    private String nickName;
    
    public String getUserName() {
        return userName;
    }
    
    public void setUserName(String userName) {
        this.userName = userName;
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
}
