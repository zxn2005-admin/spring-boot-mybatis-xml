package com.neo.service;

import com.neo.common.PageResult;
import com.neo.dto.*;
import com.neo.model.User;

import java.util.List;

public interface UserService {

    PageResult<User> searchUsers(UserQueryDTO queryDTO);

    User getUserById(Long id);

    User createUser(UserCreateDTO createDTO);

    User updateUser(UserUpdateDTO updateDTO);

    void deleteUser(Long id);

    void batchDelete(BatchDeleteDTO batchDeleteDTO);

    void batchCreate(List<UserCreateDTO> createDTOList);

    String login(LoginDTO loginDTO);

    String uploadAvatar(Long userId, byte[] fileBytes, String fileName);

    List<User> exportUsers(UserQueryDTO queryDTO);
}
