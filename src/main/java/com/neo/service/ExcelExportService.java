package com.neo.service;

import com.neo.model.User;
import jakarta.servlet.http.HttpServletResponse;

import java.util.List;

public interface ExcelExportService {
    
    void exportUsers(List<User> users, HttpServletResponse response) throws Exception;
}
