package com.neo.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.neo.dto.LoginDTO;
import com.neo.dto.LoginVO;
import com.neo.dto.PageResult;
import com.neo.dto.UserQueryDTO;
import com.neo.exception.BusinessException;
import com.neo.mapper.UserMapper;
import com.neo.model.User;
import com.neo.util.JwtUtil;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public PageResult<User> queryByPage(UserQueryDTO queryDTO) {
        List<User> list = userMapper.queryByCondition(queryDTO);
        Long total = userMapper.countByCondition(queryDTO);
        return new PageResult<>(list, total, queryDTO.getPageNum(), queryDTO.getPageSize());
    }

    public void batchInsert(List<User> users) {
        for (User user : users) {
            User existUser = userMapper.getByUserName(user.getUserName());
            if (existUser != null) {
                throw new BusinessException("用户名 " + user.getUserName() + " 已存在");
            }
            if (user.getPassWord() != null) {
                user.setPassWord(passwordEncoder.encode(user.getPassWord()));
            }
        }
        userMapper.batchInsert(users);
    }

    public LoginVO login(LoginDTO loginDTO) {
        User user = userMapper.getByUserName(loginDTO.getUserName());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(loginDTO.getPassWord(), user.getPassWord())) {
            throw new BusinessException("密码错误");
        }
        String token = jwtUtil.generateToken(user.getUserName());
        return new LoginVO(user.getId(), user.getUserName(), user.getNickName(), token);
    }
}
