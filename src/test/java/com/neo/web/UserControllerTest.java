package com.neo.web;

import com.neo.common.PageResult;
import com.neo.dto.*;
import com.neo.enums.UserSexEnum;
import com.neo.model.User;
import com.neo.service.ExcelExportService;
import com.neo.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class UserControllerTest {
    
    private MockMvc mockMvc;
    
    @Mock
    private UserService userService;
    
    @Mock
    private ExcelExportService excelExportService;
    
    @InjectMocks
    private UserController userController;
    
    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();
    }
    
    @Test
    void testGetAll() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUserName("test");
        
        when(userService.getAll()).thenReturn(Arrays.asList(user));
        
        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
    
    @Test
    void testGetOne() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setUserName("test");
        
        when(userService.getOne(1L)).thenReturn(user);
        
        mockMvc.perform(get("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
    
    @Test
    void testCreate() throws Exception {
        doNothing().when(userService).create(any(UserCreateRequest.class));
        
        String requestBody = "{\"userName\":\"test\",\"passWord\":\"123456\",\"userSex\":\"MAN\"}";
        
        mockMvc.perform(post("/api/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
    
    @Test
    void testDelete() throws Exception {
        doNothing().when(userService).delete(1L);
        
        mockMvc.perform(delete("/api/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }
}
