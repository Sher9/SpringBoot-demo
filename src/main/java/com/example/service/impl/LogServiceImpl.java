package com.example.service.impl;

import com.example.entity.LoginLog;
import com.example.entity.OperationLog;
import com.example.mapper.LoginLogMapper;
import com.example.mapper.OperationLogMapper;
import com.example.service.LogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * 日志服务实现类
 */
@Service
public class LogServiceImpl implements LogService {

    @Autowired
    private LoginLogMapper loginLogMapper;

    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 异步记录登录日志
     */
    @Override
    @Async
    public void saveLoginLog(LoginLog loginLog) {
        loginLogMapper.insert(loginLog);
    }

    /**
     * 异步记录操作日志
     */
    @Override
    @Async
    public void saveOperationLog(OperationLog operationLog) {
        operationLogMapper.insert(operationLog);
    }
}
