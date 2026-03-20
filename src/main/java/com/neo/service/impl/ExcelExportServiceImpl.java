package com.neo.service.impl;

import com.neo.model.User;
import com.neo.service.ExcelExportService;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ExcelExportServiceImpl implements ExcelExportService {
    
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    
    @Override
    public void exportUsers(List<User> users, HttpServletResponse response) throws Exception {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("用户数据");
        
        Row headerRow = sheet.createRow(0);
        String[] headers = {"ID", "用户名", "性别", "昵称", "头像", "状态", "创建时间", "更新时间"};
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            CellStyle style = workbook.createCellStyle();
            Font font = workbook.createFont();
            font.setBold(true);
            style.setFont(font);
            cell.setCellStyle(style);
        }
        
        int rowNum = 1;
        for (User user : users) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(user.getId());
            row.createCell(1).setCellValue(user.getUserName() != null ? user.getUserName() : "");
            row.createCell(2).setCellValue(user.getUserSex() != null ? user.getUserSex().name() : "");
            row.createCell(3).setCellValue(user.getNickName() != null ? user.getNickName() : "");
            row.createCell(4).setCellValue(user.getAvatar() != null ? user.getAvatar() : "");
            row.createCell(5).setCellValue(user.getStatus() != null ? (user.getStatus() == 1 ? "启用" : "禁用") : "");
            row.createCell(6).setCellValue(user.getCreateTime() != null ? user.getCreateTime().format(DATE_FORMATTER) : "");
            row.createCell(7).setCellValue(user.getUpdateTime() != null ? user.getUpdateTime().format(DATE_FORMATTER) : "");
        }
        
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment;filename=" + 
                URLEncoder.encode("用户数据.xlsx", StandardCharsets.UTF_8));
        
        workbook.write(response.getOutputStream());
        workbook.close();
    }
}
