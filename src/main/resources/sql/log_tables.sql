-- 登录日志表
CREATE TABLE IF NOT EXISTS login_log (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    login_ip VARCHAR(50) COMMENT '登录IP',
    login_location VARCHAR(100) COMMENT '登录地点',
    status TINYINT DEFAULT 0 COMMENT '登录状态（0失败 1成功）',
    login_type TINYINT DEFAULT 0 COMMENT '登录类型（0密码登录 1短信登录 2扫码登录）',
    error_msg VARCHAR(500) COMMENT '错误信息',
    user_agent TEXT COMMENT '用户代理（浏览器信息）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_login_ip (login_ip),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='登录日志表';

-- 操作日志表
CREATE TABLE IF NOT EXISTS operation_log (
    log_id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '日志ID',
    user_id BIGINT COMMENT '用户ID',
    username VARCHAR(50) COMMENT '用户名',
    module VARCHAR(50) COMMENT '操作模块',
    operation_type VARCHAR(20) COMMENT '操作类型（新增/修改/删除/查询）',
    description VARCHAR(200) COMMENT '操作描述',
    request_url VARCHAR(500) COMMENT '请求URL',
    request_method VARCHAR(10) COMMENT '请求方法（GET/POST/PUT/DELETE）',
    request_params TEXT COMMENT '请求参数',
    response_result TEXT COMMENT '响应结果',
    status TINYINT DEFAULT 0 COMMENT '操作状态（0失败 1成功）',
    error_msg TEXT COMMENT '错误信息',
    operation_ip VARCHAR(50) COMMENT '操作IP',
    user_agent TEXT COMMENT '用户代理',
    duration BIGINT COMMENT '操作时间（毫秒）',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_user_id (user_id),
    INDEX idx_module (module),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';
