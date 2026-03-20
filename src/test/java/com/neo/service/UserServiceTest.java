package com.neo.service;

import com.neo.common.PageResult;
import com.neo.dto.*;
import com.neo.enums.UserSexEnum;
import com.neo.mapper.UserMapper;
import com.neo.model.User;
import com.neo.service.impl.UserServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class UserServiceTest {
    
    @Mock
    private UserMapper userMapper;
    
    @Mock
    private PasswordEncoder passwordEncoder;
    
    @InjectMocks
    private UserServiceImpl userService;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }
    
    @Test
    void testGetAll() {
        User user = new User();
        user.setId(1L);
        user.setUserName("test");
        user.setUserSex(UserSexEnum.MAN);
        
        when(userMapper.getAll()).thenReturn(Arrays.asList(user));
        
        List<User> users = userService.getAll();
        
        assertNotNull(users);
        assertEquals(1, users.size());
        assertEquals("test", users.get(0).getUserName());
    }
    
    @Test
    void testCreate() {
        UserCreateRequest request = new UserCreateRequest();
        request.setUserName("newuser");
        request.setPassWord("password");
        request.setUserSex(UserSexEnum.MAN);
        
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");
        doNothing().when(userMapper).insert(any(User.class));
        
        userService.create(request);
        
        verify(userMapper, times(1)).insert(any(User.class));
    }
    
    @Test
    void testBatchInsert() {
        UserCreateRequest userRequest = new UserCreateRequest();
        userRequest.setUserName("user1");
        userRequest.setPassWord("password");
        userRequest.setUserSex(UserSexEnum.MAN);
        
        BatchInsertRequest request = new BatchInsertRequest();
        request.setUsers(Arrays.asList(userRequest));
        
        when(passwordEncoder.encode(any())).thenReturn("encodedPassword");
        doNothing().when(userMapper).insertBatch(any());
        
        userService.batchInsert(request);
        
        verify(userMapper, times(1)).insertBatch(any());
    }
    
    @Test
    void testBatchDelete() {
        BatchDeleteRequest request = new BatchDeleteRequest();
        request.setIds(Arrays.asList(1L, 2L, 3L));
        
        doNothing().when(userMapper).deleteBatch(any());
        
        userService.batchDelete(request);
        
        verify(userMapper, times(1)).deleteBatch(any());
    }
}
