package com.neo.model;

import java.io.Serializable;

import com.neo.enums.UserSexEnum;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "用户信息")
public class User implements Serializable {

	private static final long serialVersionUID = 1L;
	
	@Schema(description = "用户ID")
	private Long id;
	
	@Schema(description = "用户名", required = true)
	@NotBlank(message = "用户名不能为空")
	@Size(min = 3, max = 32, message = "用户名长度必须在3-32个字符之间")
	private String userName;
	
	@Schema(description = "密码", required = true)
	@NotBlank(message = "密码不能为空")
	@Size(min = 6, max = 32, message = "密码长度必须在6-32个字符之间")
	private String passWord;
	
	@Schema(description = "用户性别")
	@NotNull(message = "性别不能为空")
	private UserSexEnum userSex;
	
	@Schema(description = "昵称")
	@Size(max = 32, message = "昵称长度不能超过32个字符")
	private String nickName;

	public User() {
		super();
	}

	public User(String userName, String passWord, UserSexEnum userSex) {
		super();
		this.passWord = passWord;
		this.userName = userName;
		this.userSex = userSex;
	}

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

	@Override
	public String toString() {
		return "userName " + this.userName + ", pasword " + this.passWord + "sex " + userSex.name();
	}

}