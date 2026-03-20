package com.neo.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import com.neo.dto.UserQueryDTO;
import com.neo.model.User;

public interface UserMapper {
	
	List<User> getAll();
	
	User getOne(Long id);

	void insert(User user);

	void update(User user);

	void delete(Long id);
	
	List<User> queryByCondition(@Param("query") UserQueryDTO query);
	
	Long countByCondition(@Param("query") UserQueryDTO query);
	
	void batchInsert(@Param("list") List<User> users);
	
	void batchDelete(@Param("ids") List<Long> ids);
	
	User getByUserName(String userName);
}