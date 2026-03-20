package com.neo.mapper;

import java.util.List;

import com.neo.dto.UserQueryRequest;
import com.neo.model.User;
import org.apache.ibatis.annotations.Param;

public interface UserMapper {
	
	List<User> getAll();
	
	List<User> findByCondition(UserQueryRequest request);
	
	User getOne(Long id);

	void insert(User user);

	void insertBatch(@Param("users") List<User> users);

	void update(User user);

	void delete(Long id);

	void deleteBatch(@Param("ids") List<Long> ids);

}
