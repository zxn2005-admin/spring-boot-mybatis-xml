package com.neo.service;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.neo.dto.LoginDTO;
import com.neo.dto.LoginVO;
import com.neo.dto.PageResult;
import com.neo.dto.UserQueryDTO;
import com.neo.enums.UserSexEnum;
import com.neo.exception.BusinessException;
import com.neo.model.User;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
public class UserServiceTest {

    @Autowired
    private UserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Test
    public void testQueryByPage() {
        UserQueryDTO queryDTO = new UserQueryDTO();
        queryDTO.setPageNum(1);
        queryDTO.setPageSize(10);
        queryDTO.setUserName("test");
        
        PageResult<User> pageResult = userService.queryByPage(queryDTO);
        
        assertNotNull(pageResult);
        assertNotNull(pageResult.getList());
        assertTrue(pageResult.getTotal() >= 0);
    }

    @Test
    public void testBatchInsert() {
        List<User> users = new ArrayList<>();
        
        User user1 = new User();
        user1.setUserName("batch_user1");
        user1.setPassWord("123456");
        user1.setUserSex(UserSexEnum.MAN);
        user1.setNickName("批量用户1");
        
        User user2 = new User();
        user2.setUserName("batch_user2");
        user2.setPassWord("123456");
        user2.setUserSex(UserSexEnum.WOMAN);
        user2.setNickName("批量用户2");
        
        users.add(user1);
        users.add(user2);
        
        assertDoesNotThrow(() -> userService.batchInsert(users));
    }

    @Test
    public void testPasswordEncoder() {
        String rawPassword = "123456";
        String encodedPassword = passwordEncoder.encode(rawPassword);
        
        assertNotNull(encodedPassword);
        assertNotEquals(rawPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(rawPassword, encodedPassword));
        assertFalse(passwordEncoder.matches("wrong_password", encodedPassword));
    }

    @Test
    public void testLoginFailure() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUserName("non_exist_user");
        loginDTO.setPassWord("123456");
        
        assertThrows(BusinessException.class, () -> userService.login(loginDTO));
    }
}
