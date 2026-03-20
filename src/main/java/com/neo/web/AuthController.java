package com.neo.web;

import com.neo.common.Result;
import com.neo.dto.JwtResponse;
import com.neo.dto.LoginRequest;
import com.neo.dto.RegisterRequest;
import com.neo.enums.UserSexEnum;
import com.neo.mapper.UserMapper;
import com.neo.model.User;
import com.neo.security.JwtTokenUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@Tag(name = "认证管理", description = "登录注册相关接口")
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtTokenUtil jwtTokenUtil;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Operation(summary = "用户登录", description = "通过用户名密码登录获取JWT令牌")
    @PostMapping("/login")
    public Result<JwtResponse> login(@Valid @RequestBody LoginRequest loginRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(loginRequest.getUsername(), loginRequest.getPassword())
        );
        
        SecurityContextHolder.getContext().setAuthentication(authentication);
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        String token = jwtTokenUtil.generateToken(userDetails);
        
        return Result.success(new JwtResponse(token, userDetails.getUsername()));
    }
    
    @Operation(summary = "用户注册", description = "注册新用户")
    @PostMapping("/register")
    public Result<Void> register(@Valid @RequestBody RegisterRequest registerRequest) {
        User existingUser = userMapper.getAll().stream()
                .filter(u -> u.getUserName().equals(registerRequest.getUsername()))
                .findFirst()
                .orElse(null);
        
        if (existingUser != null) {
            return Result.error("用户名已存在");
        }
        
        User user = new User();
        user.setUserName(registerRequest.getUsername());
        user.setPassWord(passwordEncoder.encode(registerRequest.getPassword()));
        user.setNickName(registerRequest.getNickName());
        if (registerRequest.getUserSex() != null) {
            user.setUserSex(UserSexEnum.valueOf(registerRequest.getUserSex()));
        }
        
        userMapper.insert(user);
        return Result.success();
    }
}
