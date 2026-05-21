package com.example.service;

import com.example.entity.LoginLog;
import com.example.entity.OperationLog;

/**
 * 日志服务接口
 */
public interface LogService {

    /**
     * 记录登录日志
     */
    void saveLoginLog(LoginLog loginLog);

    /**
     * 记录操作日志
     */
    void saveOperationLog(OperationLog operationLog);
}
