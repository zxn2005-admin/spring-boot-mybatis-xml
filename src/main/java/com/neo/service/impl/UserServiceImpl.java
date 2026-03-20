package com.neo.service.impl;

import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.neo.common.PageResult;
import com.neo.common.ResultCode;
import com.neo.dto.*;
import com.neo.exception.BusinessException;
import com.neo.mapper.UserMapper;
import com.neo.model.User;
import com.neo.service.UserService;
import com.neo.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;

    @Value("${file.upload.path:./uploads/avatars}")
    private String uploadPath;

    @Value("${file.upload.url-prefix:/uploads/avatars}")
    private String urlPrefix;

    @Override
    public PageResult<User> searchUsers(UserQueryDTO queryDTO) {
        PageHelper.startPage(queryDTO.getPageNum(), queryDTO.getPageSize());
        List<User> list = userMapper.search(queryDTO);
        PageInfo<User> pageInfo = new PageInfo<>(list);
        return PageResult.of(pageInfo);
    }

    @Override
    public User getUserById(Long id) {
        User user = userMapper.getOne(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        return user;
    }

    @Override
    @Transactional
    public User createUser(UserCreateDTO createDTO) {
        User existingUser = userMapper.getByUserName(createDTO.getUserName());
        if (existingUser != null) {
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
        }

        User user = new User();
        user.setUserName(createDTO.getUserName());
        user.setPassWord(passwordEncoder.encode(createDTO.getPassWord()));
        user.setUserSex(createDTO.getUserSex());
        user.setNickName(createDTO.getNickName());

        userMapper.insert(user);
        return userMapper.getOne(user.getId());
    }

    @Override
    @Transactional
    public User updateUser(UserUpdateDTO updateDTO) {
        User existingUser = userMapper.getByIdWithPassword(updateDTO.getId());
        if (existingUser == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (updateDTO.getUserName() != null && !updateDTO.getUserName().equals(existingUser.getUserName())) {
            User userWithSameName = userMapper.getByUserName(updateDTO.getUserName());
            if (userWithSameName != null) {
                throw new BusinessException(ResultCode.USER_ALREADY_EXISTS);
            }
        }

        User user = new User();
        user.setId(updateDTO.getId());
        user.setUserName(updateDTO.getUserName());
        if (updateDTO.getPassWord() != null && !updateDTO.getPassWord().isEmpty()) {
            user.setPassWord(passwordEncoder.encode(updateDTO.getPassWord()));
        }
        user.setUserSex(updateDTO.getUserSex());
        user.setNickName(updateDTO.getNickName());

        userMapper.update(user);
        return userMapper.getOne(updateDTO.getId());
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userMapper.getOne(id);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }
        userMapper.delete(id);
    }

    @Override
    @Transactional
    public void batchDelete(BatchDeleteDTO batchDeleteDTO) {
        if (batchDeleteDTO.getIds() == null || batchDeleteDTO.getIds().isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户ID列表不能为空");
        }
        userMapper.batchDelete(batchDeleteDTO.getIds());
    }

    @Override
    @Transactional
    public void batchCreate(List<UserCreateDTO> createDTOList) {
        if (createDTOList == null || createDTOList.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "用户列表不能为空");
        }

        // 提取所有用户名进行批量查询
        Set<String> userNames = createDTOList.stream()
                .map(UserCreateDTO::getUserName)
                .collect(Collectors.toSet());

        // 批量查询已存在的用户
        List<User> existingUsers = userMapper.getByUserNames(userNames);
        if (!existingUsers.isEmpty()) {
            String existingNames = existingUsers.stream()
                    .map(User::getUserName)
                    .collect(Collectors.joining(", "));
            throw new BusinessException(ResultCode.USER_ALREADY_EXISTS, "用户名已存在: " + existingNames);
        }

        List<User> users = createDTOList.stream().map(dto -> {
            User user = new User();
            user.setUserName(dto.getUserName());
            user.setPassWord(passwordEncoder.encode(dto.getPassWord()));
            user.setUserSex(dto.getUserSex());
            user.setNickName(dto.getNickName());
            return user;
        }).toList();

        userMapper.batchInsert(users);
    }

    @Override
    public String login(LoginDTO loginDTO) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDTO.getUserName(),
                        loginDTO.getPassWord()
                )
        );

        User user = userMapper.getByUserName(loginDTO.getUserName());
        return jwtUtil.generateToken(user.getUserName(), user.getId());
    }

    private static final List<String> ALLOWED_EXTENSIONS = Arrays.asList(".jpg", ".jpeg", ".png", ".gif", ".webp");

    @Override
    @Transactional
    public String uploadAvatar(Long userId, byte[] fileBytes, String fileName) {
        User user = userMapper.getOne(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.USER_NOT_FOUND);
        }

        if (fileBytes == null || fileBytes.length == 0) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件内容不能为空");
        }

        if (fileName == null || fileName.isEmpty()) {
            throw new BusinessException(ResultCode.PARAM_ERROR, "文件名不能为空");
        }

        // 提取扩展名并校验
        String extension = "";
        int lastDotIndex = fileName.lastIndexOf(".");
        if (lastDotIndex == -1 || lastDotIndex == fileName.length() - 1) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_ALLOWED, "文件类型不允许，请上传图片文件");
        }
        extension = fileName.substring(lastDotIndex).toLowerCase();
        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_ALLOWED, "仅支持: " + ALLOWED_EXTENSIONS);
        }

        try {
            Path uploadDir = Paths.get(uploadPath);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }

            String newFileName = UUID.randomUUID().toString() + extension;
            Path filePath = uploadDir.resolve(newFileName);

            Files.write(filePath, fileBytes);

            String avatarUrl = urlPrefix + "/" + newFileName;

            // 删除旧头像
            String oldAvatar = user.getAvatar();
            if (oldAvatar != null && !oldAvatar.isEmpty()) {
                deleteOldAvatar(oldAvatar);
            }

            User updateUser = new User();
            updateUser.setId(userId);
            updateUser.setAvatar(avatarUrl);
            userMapper.update(updateUser);

            return avatarUrl;
        } catch (IOException e) {
            log.error("头像上传失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
    }

    private void deleteOldAvatar(String avatarUrl) {
        try {
            String fileName = avatarUrl.substring(avatarUrl.lastIndexOf("/") + 1);
            Path oldFile = Paths.get(uploadPath, fileName);
            if (Files.exists(oldFile)) {
                Files.delete(oldFile);
                log.info("删除旧头像: {}", oldFile);
            }
        } catch (Exception e) {
            log.warn("删除旧头像失败: {}", avatarUrl, e);
        }
    }

    @Override
    public List<User> exportUsers(UserQueryDTO queryDTO) {
        return userMapper.search(queryDTO);
    }
}
