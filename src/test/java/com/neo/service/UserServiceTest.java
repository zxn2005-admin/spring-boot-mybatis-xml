package com.neo.service;

import com.neo.dto.LoginDTO;
import com.neo.dto.UserCreateDTO;
import com.neo.dto.UserQueryDTO;
import com.neo.dto.UserUpdateDTO;
import com.neo.enums.UserSexEnum;
import com.neo.exception.BusinessException;
import com.neo.model.User;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Test
    void testCreateUser() {
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUserName("test_new_user_" + System.currentTimeMillis());
        createDTO.setPassWord("123456");
        createDTO.setUserSex(UserSexEnum.MAN);
        createDTO.setNickName("测试新用户");

        User user = userService.createUser(createDTO);

        assertNotNull(user);
        assertNotNull(user.getId());
        assertEquals(createDTO.getUserName(), user.getUserName());
        assertEquals(createDTO.getNickName(), user.getNickName());
    }

    @Test
    void testCreateUserWithDuplicateUsername() {
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUserName("admin");
        createDTO.setPassWord("123456");
        createDTO.setUserSex(UserSexEnum.MAN);

        assertThrows(BusinessException.class, () -> userService.createUser(createDTO));
    }

    @Test
    void testGetUserById() {
        User user = userService.getUserById(1L);
        assertNotNull(user);
    }

    @Test
    void testGetUserByIdNotFound() {
        assertThrows(BusinessException.class, () -> userService.getUserById(99999L));
    }

    @Test
    void testUpdateUser() {
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUserName("update_test_" + System.currentTimeMillis());
        createDTO.setPassWord("123456");
        createDTO.setUserSex(UserSexEnum.MAN);
        createDTO.setNickName("原始昵称");

        User user = userService.createUser(createDTO);

        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setId(user.getId());
        updateDTO.setNickName("更新后的昵称");

        User updatedUser = userService.updateUser(updateDTO);

        assertEquals("更新后的昵称", updatedUser.getNickName());
    }

    @Test
    void testDeleteUser() {
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUserName("delete_test_" + System.currentTimeMillis());
        createDTO.setPassWord("123456");
        createDTO.setUserSex(UserSexEnum.MAN);

        User user = userService.createUser(createDTO);

        userService.deleteUser(user.getId());

        assertThrows(BusinessException.class, () -> userService.getUserById(user.getId()));
    }

    @Test
    void testSearchUsers() {
        UserQueryDTO queryDTO = new UserQueryDTO();
        queryDTO.setPageNum(1);
        queryDTO.setPageSize(10);

        var result = userService.searchUsers(queryDTO);

        assertNotNull(result);
        assertNotNull(result.getList());
    }

    @Test
    void testLoginSuccess() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUserName("admin");
        loginDTO.setPassWord("123456");

        String token = userService.login(loginDTO);

        assertNotNull(token);
        assertFalse(token.isEmpty());
    }

    @Test
    void testLoginFailure() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUserName("admin");
        loginDTO.setPassWord("wrong_password");

        assertThrows(BadCredentialsException.class, () -> userService.login(loginDTO));
    }
}
