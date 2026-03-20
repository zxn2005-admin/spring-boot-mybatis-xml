package com.neo.service;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.alibaba.excel.EasyExcel;
import com.neo.dto.UserExportVO;
import com.neo.mapper.UserMapper;
import com.neo.model.User;

import jakarta.servlet.http.HttpServletResponse;

@Service
public class ExcelService {

    @Autowired
    private UserMapper userMapper;

    public void exportUsers(HttpServletResponse response) throws IOException {
        List<User> users = userMapper.getAll();
        List<UserExportVO> exportList = users.stream().map(user -> {
            UserExportVO vo = new UserExportVO();
            vo.setId(user.getId());
            vo.setUserName(user.getUserName());
            vo.setUserSex(user.getUserSex() != null ? user.getUserSex().name() : "");
            vo.setNickName(user.getNickName());
            return vo;
        }).collect(Collectors.toList());

        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = "用户数据_" + System.currentTimeMillis();
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");

        EasyExcel.write(response.getOutputStream(), UserExportVO.class)
                .sheet("用户列表")
                .doWrite(exportList);
    }
}
