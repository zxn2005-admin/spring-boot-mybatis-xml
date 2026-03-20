package com.neo.web;

import com.neo.annotation.OperationLog;
import com.neo.common.PageResult;
import com.neo.common.Result;
import com.neo.dto.*;
import com.neo.model.User;
import com.neo.service.ExcelExportService;
import com.neo.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "用户管理", description = "用户相关接口")
@RestController
@RequestMapping("/api/users")
public class UserController {
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ExcelExportService excelExportService;
    
    @Operation(summary = "获取所有用户", description = "获取所有用户列表")
    @GetMapping
    @Cacheable(value = "users", key = "'all'")
    public Result<List<User>> getAll() {
        return Result.success(userService.getAll());
    }
    
    @Operation(summary = "分页查询用户", description = "支持多条件搜索和分页")
    @GetMapping("/page")
    public Result<PageResult<User>> findByPage(UserQueryRequest request) {
        return Result.success(userService.findByPage(request));
    }
    
    @Operation(summary = "根据ID获取用户", description = "根据用户ID获取用户详情")
    @GetMapping("/{id}")
    public Result<User> getOne(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        return Result.success(userService.getOne(id));
    }
    
    @Operation(summary = "创建用户", description = "新增用户信息")
    @PostMapping
    @CacheEvict(value = "users", allEntries = true)
    @OperationLog("创建用户")
    public Result<Void> create(@Valid @RequestBody UserCreateRequest request) {
        userService.create(request);
        return Result.success();
    }
    
    @Operation(summary = "更新用户", description = "更新用户信息")
    @PutMapping("/{id}")
    @CacheEvict(value = "users", allEntries = true)
    @OperationLog("更新用户")
    public Result<Void> update(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Valid @RequestBody UserUpdateRequest request) {
        request.setId(id);
        userService.update(request);
        return Result.success();
    }
    
    @Operation(summary = "删除用户", description = "根据ID删除用户")
    @DeleteMapping("/{id}")
    @CacheEvict(value = "users", allEntries = true)
    @OperationLog("删除用户")
    public Result<Void> delete(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        userService.delete(id);
        return Result.success();
    }
    
    @Operation(summary = "批量新增用户", description = "批量插入用户信息")
    @PostMapping("/batch")
    @CacheEvict(value = "users", allEntries = true)
    @OperationLog("批量新增用户")
    public Result<Void> batchInsert(@Valid @RequestBody BatchInsertRequest request) {
        userService.batchInsert(request);
        return Result.success();
    }
    
    @Operation(summary = "批量删除用户", description = "批量删除用户信息")
    @DeleteMapping("/batch")
    @CacheEvict(value = "users", allEntries = true)
    @OperationLog("批量删除用户")
    public Result<Void> batchDelete(@Valid @RequestBody BatchDeleteRequest request) {
        userService.batchDelete(request);
        return Result.success();
    }
    
    @Operation(summary = "导出用户数据", description = "导出用户数据到Excel")
    @GetMapping("/export")
    @OperationLog("导出用户数据")
    public void exportUsers(HttpServletResponse response) throws Exception {
        List<User> users = userService.getAll();
        excelExportService.exportUsers(users, response);
    }
    
    @Operation(summary = "上传用户头像", description = "上传用户头像图片并更新用户信息")
    @PostMapping("/avatar/{id}")
    @CacheEvict(value = "users", allEntries = true)
    @OperationLog("上传用户头像")
    public Result<Map<String, String>> uploadAvatar(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Parameter(description = "头像文件") @RequestParam("file") MultipartFile file) throws IOException {
        
        if (file.isEmpty()) {
            return Result.error(400, "上传文件不能为空");
        }
        
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            return Result.error(400, "只能上传图片文件");
        }
        
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename != null ? originalFilename.substring(originalFilename.lastIndexOf(".")) : ".jpg";
        String fileName = "avatar_" + id + "_" + System.currentTimeMillis() + suffix;
        
        String uploadPath = System.getProperty("user.dir") + "/uploads/";
        java.io.File dir = new java.io.File(uploadPath);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        
        java.io.File targetFile = new java.io.File(uploadPath + fileName);
        file.transferTo(targetFile);
        
        String avatarUrl = "/uploads/" + fileName;
        
        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setId(id);
        updateRequest.setAvatar(avatarUrl);
        userService.update(updateRequest);
        
        Map<String, String> result = new HashMap<>();
        result.put("url", avatarUrl);
        result.put("fileName", fileName);
        
        return Result.success(result);
    }
}
