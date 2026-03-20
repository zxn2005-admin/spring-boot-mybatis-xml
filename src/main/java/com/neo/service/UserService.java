package com.neo.service;

import com.neo.common.PageResult;
import com.neo.dto.*;
import com.neo.model.User;

import java.util.List;

public interface UserService {
    
    List<User> getAll();
    
    PageResult<User> findByPage(UserQueryRequest request);
    
    User getOne(Long id);
    
    void create(UserCreateRequest request);
    
    void update(UserUpdateRequest request);
    
    void delete(Long id);
    
    void batchInsert(BatchInsertRequest request);
    
    void batchDelete(BatchDeleteRequest request);
}
