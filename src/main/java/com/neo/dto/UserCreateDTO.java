package com.neo.dto;

import com.neo.enums.UserSexEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserCreateDTO {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 3, max = 32, message = "用户名长度必须在3-32个字符之间")
    private String userName;

    @NotBlank(message = "密码不能为空")
    @Size(min = 6, max = 32, message = "密码长度必须在6-32个字符之间")
    private String passWord;

    @NotNull(message = "性别不能为空")
    private UserSexEnum userSex;

    @Size(max = 32, message = "昵称长度不能超过32个字符")
    private String nickName;
}
