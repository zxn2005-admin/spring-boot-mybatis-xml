package com.neo.dto;

import com.neo.enums.UserSexEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class UserUpdateDTO {

    @NotNull(message = "用户ID不能为空")
    private Long id;

    @Size(min = 3, max = 32, message = "用户名长度必须在3-32个字符之间")
    private String userName;

    @Size(min = 6, max = 32, message = "密码长度必须在6-32个字符之间")
    private String passWord;

    private UserSexEnum userSex;

    @Size(max = 32, message = "昵称长度不能超过32个字符")
    private String nickName;
}
