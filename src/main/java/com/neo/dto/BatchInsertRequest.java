package com.neo.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class BatchInsertRequest {
    
    @Valid
    @NotEmpty(message = "用户列表不能为空")
    private List<UserCreateRequest> users;
    
    public List<UserCreateRequest> getUsers() {
        return users;
    }
    
    public void setUsers(List<UserCreateRequest> users) {
        this.users = users;
    }
}
