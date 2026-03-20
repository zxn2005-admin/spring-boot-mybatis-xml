package com.neo.mapper;

import com.neo.dto.UserQueryDTO;
import com.neo.model.User;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Set;

public interface UserMapper {

    List<User> getAll();

    User getOne(Long id);

    User getByUserName(String userName);

    List<User> getByUserNames(@Param("userNames") Set<String> userNames);

    void insert(User user);

    void update(User user);

    void delete(Long id);

    void batchDelete(@Param("ids") List<Long> ids);

    void batchInsert(@Param("list") List<User> list);

    List<User> search(UserQueryDTO queryDTO);

    User getByIdWithPassword(Long id);
}
