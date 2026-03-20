package com.neo.web;

import java.io.IOException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.neo.common.Result;
import com.neo.dto.LoginDTO;
import com.neo.dto.LoginVO;
import com.neo.dto.PageResult;
import com.neo.dto.UserQueryDTO;
import com.neo.exception.BusinessException;
import com.neo.model.User;
import com.neo.mapper.UserMapper;
import com.neo.service.ExcelService;
import com.neo.service.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/users")
@Tag(name = "用户管理", description = "用户CRUD操作")
public class UserController {
	
	@Autowired
	private UserMapper userMapper;
	
	@Autowired
	private PasswordEncoder passwordEncoder;
	
	@Autowired
	private UserService userService;
	
	@Autowired
	private ExcelService excelService;
	
	@GetMapping
	@Operation(summary = "获取所有用户列表")
	@Cacheable(value = "userCache", key = "'allUsers'")
	public Result<List<User>> getUsers() {
		List<User> users = userMapper.getAll();
		return Result.success(users);
	}
	
	@GetMapping("/{id}")
	@Operation(summary = "根据ID获取用户信息")
	@Cacheable(value = "userCache", key = "#id")
	public Result<User> getUser(@Parameter(description = "用户ID") @PathVariable Long id) {
		User user = userMapper.getOne(id);
		if (user == null) {
			throw new BusinessException("用户不存在");
		}
		return Result.success(user);
	}
	
	@PostMapping("/register")
	@Operation(summary = "用户注册")
	public Result<Void> register(@Validated @RequestBody User user) {
		User existUser = userMapper.getByUserName(user.getUserName());
		if (existUser != null) {
			throw new BusinessException("用户名已存在");
		}
		user.setPassWord(passwordEncoder.encode(user.getPassWord()));
		userMapper.insert(user);
		return Result.success();
	}
	
	@PostMapping
	@Operation(summary = "新增用户")
	@CacheEvict(value = "userCache", allEntries = true)
	public Result<Void> save(@Validated @RequestBody User user) {
		User existUser = userMapper.getByUserName(user.getUserName());
		if (existUser != null) {
			throw new BusinessException("用户名已存在");
		}
		user.setPassWord(passwordEncoder.encode(user.getPassWord()));
		userMapper.insert(user);
		return Result.success();
	}
	
	@PutMapping("/{id}")
	@Operation(summary = "更新用户信息")
	@CacheEvict(value = "userCache", allEntries = true)
	public Result<Void> update(@Parameter(description = "用户ID") @PathVariable Long id, 
			@Validated @RequestBody User user) {
		User existUser = userMapper.getOne(id);
		if (existUser == null) {
			throw new BusinessException("用户不存在");
		}
		user.setId(id);
		if (user.getPassWord() != null) {
			user.setPassWord(passwordEncoder.encode(user.getPassWord()));
		}
		userMapper.update(user);
		return Result.success();
	}
	
	@DeleteMapping("/{id}")
	@Operation(summary = "删除用户")
	@CacheEvict(value = "userCache", allEntries = true)
	public Result<Void> delete(@Parameter(description = "用户ID") @PathVariable Long id) {
		User existUser = userMapper.getOne(id);
		if (existUser == null) {
			throw new BusinessException("用户不存在");
		}
		userMapper.delete(id);
		return Result.success();
	}
	
	@PostMapping("/page")
	@Operation(summary = "分页查询用户列表")
	public Result<PageResult<User>> queryByPage(@Validated @RequestBody UserQueryDTO queryDTO) {
		PageResult<User> pageResult = userService.queryByPage(queryDTO);
		return Result.success(pageResult);
	}
	
	@PostMapping("/batch")
	@Operation(summary = "批量新增用户")
	@CacheEvict(value = "userCache", allEntries = true)
	public Result<Void> batchInsert(@Validated @RequestBody List<User> users) {
		userService.batchInsert(users);
		return Result.success();
	}
	
	@DeleteMapping("/batch")
	@Operation(summary = "批量删除用户")
	@CacheEvict(value = "userCache", allEntries = true)
	public Result<Void> batchDelete(@RequestBody List<Long> ids) {
		if (ids == null || ids.isEmpty()) {
			throw new BusinessException("删除的用户ID列表不能为空");
		}
		userMapper.batchDelete(ids);
		return Result.success();
	}
	
	@PostMapping("/login")
	@Operation(summary = "用户登录")
	public Result<LoginVO> login(@Validated @RequestBody LoginDTO loginDTO) {
		LoginVO loginVO = userService.login(loginDTO);
		return Result.success(loginVO);
	}
	
	@GetMapping("/export")
	@Operation(summary = "导出用户数据Excel")
	public void exportUsers(HttpServletResponse response) throws IOException {
		excelService.exportUsers(response);
	}
}