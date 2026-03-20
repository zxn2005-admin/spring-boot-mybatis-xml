package com.neo.service;

import com.neo.model.OperationLog;

public interface OperationLogService {

    void saveLogAsync(OperationLog operationLog);
}
