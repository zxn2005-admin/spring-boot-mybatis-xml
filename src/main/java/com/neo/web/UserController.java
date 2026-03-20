package com.neo.web;

import com.neo.annotation.OperationLog;
import com.neo.common.PageResult;
import com.neo.common.Result;
import com.neo.dto.*;
import com.neo.model.User;
import com.neo.service.UserService;
import com.neo.util.ExcelUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Tag(name = "用户管理", description = "用户相关的CRUD操作")
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @Operation(summary = "分页查询用户列表", description = "支持按用户名、性别、昵称进行多条件搜索")
    @GetMapping
    public Result<PageResult<User>> searchUsers(@Valid UserQueryDTO queryDTO) {
        PageResult<User> result = userService.searchUsers(queryDTO);
        return Result.success(result);
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<User> getUser(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    @Operation(summary = "创建用户")
    @OperationLog("创建用户")
    @PostMapping
    public Result<User> createUser(@Valid @RequestBody UserCreateDTO createDTO) {
        User user = userService.createUser(createDTO);
        return Result.success("用户创建成功", user);
    }

    @Operation(summary = "更新用户信息")
    @OperationLog("更新用户")
    @PutMapping("/{id}")
    public Result<User> updateUser(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @Valid @RequestBody UserUpdateDTO updateDTO) {
        updateDTO.setId(id);
        User user = userService.updateUser(updateDTO);
        return Result.success("用户更新成功", user);
    }

    @Operation(summary = "删除用户")
    @OperationLog("删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(
            @Parameter(description = "用户ID") @PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("用户删除成功");
    }

    @Operation(summary = "批量删除用户")
    @OperationLog("批量删除用户")
    @DeleteMapping("/batch")
    public Result<Void> batchDelete(@Valid @RequestBody BatchDeleteDTO batchDeleteDTO) {
        userService.batchDelete(batchDeleteDTO);
        return Result.success("批量删除成功");
    }

    @Operation(summary = "批量创建用户")
    @OperationLog("批量创建用户")
    @PostMapping("/batch")
    public Result<Void> batchCreate(@Valid @RequestBody List<UserCreateDTO> createDTOList) {
        userService.batchCreate(createDTOList);
        return Result.success("批量创建成功");
    }

    @Operation(summary = "上传用户头像")
    @OperationLog("上传头像")
    @PostMapping("/{id}/avatar")
    public Result<String> uploadAvatar(
            @Parameter(description = "用户ID") @PathVariable Long id,
            @RequestParam("file") MultipartFile file) throws IOException {
        String avatarUrl = userService.uploadAvatar(id, file.getBytes(), file.getOriginalFilename());
        return Result.success("头像上传成功", avatarUrl);
    }

    @Operation(summary = "导出用户数据到Excel")
    @GetMapping("/export")
    public void exportUsers(@Valid UserQueryDTO queryDTO, HttpServletResponse response) throws IOException {
        List<User> users = userService.exportUsers(queryDTO);

        String fileName = URLEncoder.encode("用户数据_" + System.currentTimeMillis() + ".xlsx", StandardCharsets.UTF_8);
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=" + fileName);

        ExcelUtil.exportUsers(users, response.getOutputStream());
    }
}
