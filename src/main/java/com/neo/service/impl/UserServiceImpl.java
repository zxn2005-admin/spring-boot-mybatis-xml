package com.neo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.neo.common.BusinessException;
import com.neo.common.PageResult;
import com.neo.dto.*;
import com.neo.mapper.UserMapper;
import com.neo.model.User;
import com.neo.service.UserService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    @Override
    public List<User> getAll() {
        return userMapper.getAll();
    }
    
    @Override
    public PageResult<User> findByPage(UserQueryRequest request) {
        PageHelper.startPage(request.getPageNum(), request.getPageSize());
        List<User> users = userMapper.findByCondition(request);
        PageInfo<User> pageInfo = new PageInfo<>(users);
        return new PageResult<>(users, pageInfo.getTotal(), pageInfo.getPageNum(), pageInfo.getPageSize());
    }
    
    @Override
    public User getOne(Long id) {
        User user = userMapper.getOne(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return user;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void create(UserCreateRequest request) {
        User user = new User();
        BeanUtils.copyProperties(request, user);
        user.setPassWord(passwordEncoder.encode(request.getPassWord()));
        userMapper.insert(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(UserUpdateRequest request) {
        User existingUser = userMapper.getOne(request.getId());
        if (existingUser == null) {
            throw new BusinessException("用户不存在");
        }
        User user = new User();
        BeanUtils.copyProperties(request, user);
        if (request.getPassWord() != null && !request.getPassWord().isEmpty()) {
            user.setPassWord(passwordEncoder.encode(request.getPassWord()));
        }
        userMapper.update(user);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        User user = userMapper.getOne(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        userMapper.delete(id);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchInsert(BatchInsertRequest request) {
        List<User> users = request.getUsers().stream().map(userCreateRequest -> {
            User user = new User();
            BeanUtils.copyProperties(userCreateRequest, user);
            user.setPassWord(passwordEncoder.encode(userCreateRequest.getPassWord()));
            return user;
        }).collect(Collectors.toList());
        userMapper.insertBatch(users);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(BatchDeleteRequest request) {
        userMapper.deleteBatch(request.getIds());
    }
}
