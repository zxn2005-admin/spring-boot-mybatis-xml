package com.neo.mapper;

import com.neo.model.OperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface OperationLogMapper {

    void insert(OperationLog operationLog);

    List<OperationLog> getAll();

    List<OperationLog> getByUserId(@Param("userId") Long userId);
}
