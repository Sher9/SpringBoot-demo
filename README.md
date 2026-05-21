# SpringBoot 后台管理系统

基于 **SpringBoot + Sa-Token + MyBatisPlus + Druid + MySQL + Redis + Hutool + Lombok** 构建的后台管理系统。

## 📁 项目目录结构

```
com.example
├── config                    # 全局配置类
│   ├── SaTokenConfig.java   # Sa-Token权限配置
│   ├── MybatisPlusConfig.java   # MyBatis-Plus配置
│   ├── DruidConfig.java     # Druid数据源配置
│   └── RedisConfig.java     # Redis配置
│
├── controller                # 控制器接口
│   ├── AuthController.java  # 认证控制器（登录/登出）
│   ├── UserController.java  # 用户管理控制器
│   ├── RoleController.java  # 角色管理控制器
│   └── PermissionController.java  # 权限管理控制器
│
├── service                   # 业务接口
│   ├── UserService.java
│   ├── RoleService.java
│   ├── PermissionService.java
│   └── impl                  # 业务实现类
│       ├── UserServiceImpl.java
│       ├── RoleServiceImpl.java
│       └── PermissionServiceImpl.java
│
├── mapper                    # MyBatis-Plus持久层
│   ├── UserMapper.java
│   ├── RoleMapper.java
│   ├── PermissionMapper.java
│   ├── UserRoleMapper.java
│   └── RolePermissionMapper.java
│
├── entity                    # 数据库实体
│   ├── User.java            # 用户实体
│   ├── Role.java            # 角色实体
│   ├── Permission.java      # 权限实体
│   ├── UserRole.java        # 用户角色关联实体
│   └── RolePermission.java  # 角色权限关联实体
│
├── dto                       # 接收参数对象
│   ├── LoginDTO.java        # 登录请求DTO
│   ├── UserDTO.java         # 用户请求DTO
│   ├── RoleDTO.java         # 角色请求DTO
│   └── PermissionDTO.java   # 权限请求DTO
│
├── vo                        # 返回前端视图对象
│   ├── LoginVO.java         # 登录响应VO
│   ├── UserVO.java          # 用户响应VO
│   ├── RoleVO.java          # 角色响应VO
│   └── PermissionVO.java    # 权限响应VO
│
├── common                    # 公共模块
│   ├── result                # 统一返回类
│   │   ├── Result.java      # 统一返回结果
│   │   └── ResultCode.java  # 返回状态码枚举
│   ├── exception             # 全局异常
│   │   ├── BusinessException.java   # 自定义业务异常
│   │   └── GlobalExceptionHandler.java  # 全局异常处理器
│   └── util                  # 自定义工具类
│       ├── UserUtil.java    # 用户工具类
│       └── PasswordUtil.java  # 密码工具类
│
├── security                  # 权限相关
│   └── (Sa-Token配置已整合到config中)
│
├── annotation                # 自定义注解
│   └── OperationLog.java    # 操作日志注解
│
└── filter                    # 过滤器
    └── (Sa-Token拦截器已整合到config中)
```

## 🚀 技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| SpringBoot | 2.7.14 | 核心框架 |
| Sa-Token | 1.35.0.RC | 权限认证框架 |
| MyBatis-Plus | 3.5.3.1 | ORM框架 |
| Druid | 1.2.16 | 数据库连接池 |
| MySQL | 8.0.33 | 数据库 |
| Redis | - | 缓存/Session存储 |
| Hutool | 5.8.18 | Java工具类库 |
| Lombok | - | 简化代码 |

## 📋 功能特性

### 1. 认证功能
- ✅ 用户登录（用户名+密码）
- ✅ 用户登出
- ✅ Token管理（基于Sa-Token）
- ✅ 登录状态校验
- ✅ 密码加密（SHA256）

### 2. 用户管理
- ✅ 用户CRUD操作
- ✅ 分页查询用户列表
- ✅ 为用户分配角色
- ✅ 获取用户角色列表
- ✅ 获取当前登录用户信息

### 3. 角色管理
- ✅ 角色CRUD操作
- ✅ 分页查询角色列表
- ✅ 为角色分配权限
- ✅ 获取角色权限列表
- ✅ 查询所有角色

### 4. 权限管理
- ✅ 权限CRUD操作
- ✅ 分页查询权限列表
- ✅ 权限树形结构展示
- ✅ 查询所有权限
- ✅ 支持菜单、按钮、接口三种权限类型

### 5. 安全特性
- ✅ 基于Sa-Token的认证授权
- ✅ 接口权限校验
- ✅ 全局异常处理
- ✅ 参数校验
- ✅ 逻辑删除
- ✅ SQL防注入

### 6. 其他特性
- ✅ 统一返回格式
- ✅ 自动填充创建/更新时间
- ✅ 分页查询
- ✅ Redis缓存支持
- ✅ Druid监控

## 🔧 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 5.7+ / 8.0+
- Redis 5.0+

## 📦 快速开始

### 1. 克隆项目
```bash
git clone <repository-url>
cd SpringBoot-demo
```

### 2. 创建数据库
执行 `src/main/resources/sql/init.sql` 脚本创建数据库和表：
```bash
mysql -u root -p < src/main/resources/sql/init.sql
```

### 3. 修改配置
编辑 `src/main/resources/application.yml`，修改以下配置：
```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/admin_db
    username: your_username
    password: your_password
  redis:
    host: localhost
    port: 6379
    password: your_redis_password  # 如果没有密码则留空
```

### 4. 启动Redis
确保Redis服务已启动：
```bash
redis-server
```

### 5. 编译运行
```bash
mvn clean install
mvn spring-boot:run
```

或者直接运行 `Application.java` 主类。

### 6. 访问系统
- **应用地址**: http://localhost:8080/api
- **Druid监控**: http://localhost:8080/api/druid
  - 用户名: admin
  - 密码: admin

## 🔑 默认账号

| 用户名 | 密码 | 角色 | 说明 |
|--------|------|------|------|
| admin | admin123 | 超级管理员 | 拥有所有权限 |

## 📡 API接口文档

### 在线文档
项目集成了 **Knife4j** (Swagger增强版)，启动后可访问：
- **Knife4j文档地址**: http://localhost:8080/api/doc.html
- **Swagger原生地址**: http://localhost:8080/api/swagger-ui/

在线文档支持：
- 📝 接口在线调试
- 📋 自动生成文档
- 🔐 Token自动填充
- 📥 模型定义查看
- 💻 代码生成

### 认证接口

| 接口 | 方法 | 路径 | 说明 |
|------|------|------|------|
| 登录 | POST | `/api/auth/login` | 用户登录 |
| 登出 | POST | `/api/auth/logout` | 用户登出 |
| 获取用户信息 | GET | `/api/auth/info` | 获取当前登录用户信息 |

**登录请求示例**:
```json
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```

**登录响应示例**:
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "xxxxx-xxxxx-xxxxx",
    "userId": 1,
    "username": "admin",
    "nickname": "超级管理员"
  },
  "timestamp": 1234567890
}
```

### 用户管理接口

| 接口 | 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|------|
| 获取用户详情 | GET | `/api/user/{id}` | 根据ID获取用户 | - |
| 分页查询 | GET | `/api/user/list?pageNum=1&pageSize=10&username=xxx` | 分页查询用户列表 | system:user:query |
| 新增用户 | POST | `/api/user` | 新增用户 | system:user:add |
| 更新用户 | PUT | `/api/user` | 更新用户 | system:user:edit |
| 删除用户 | DELETE | `/api/user/{id}` | 删除用户 | system:user:delete |
| 分配角色 | POST | `/api/user/assignRoles/{userId}` | 为用户分配角色 | - |
| 获取角色ID | GET | `/api/user/roleIds/{userId}` | 获取用户角色ID列表 | - |

### 角色管理接口

| 接口 | 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|------|
| 获取角色详情 | GET | `/api/role/{id}` | 根据ID获取角色 | - |
| 分页查询 | GET | `/api/role/list?pageNum=1&pageSize=10&roleName=xxx` | 分页查询角色列表 | system:role:query |
| 查询所有 | GET | `/api/role/all` | 查询所有角色 | - |
| 新增角色 | POST | `/api/role` | 新增角色 | system:role:add |
| 更新角色 | PUT | `/api/role` | 更新角色 | system:role:edit |
| 删除角色 | DELETE | `/api/role/{id}` | 删除角色 | system:role:delete |
| 分配权限 | POST | `/api/role/assignPermissions/{roleId}` | 为角色分配权限 | - |
| 获取权限ID | GET | `/api/role/permissionIds/{roleId}` | 获取角色权限ID列表 | - |

### 权限管理接口

| 接口 | 方法 | 路径 | 说明 | 权限 |
|------|------|------|------|------|
| 获取权限详情 | GET | `/api/permission/{id}` | 根据ID获取权限 | - |
| 分页查询 | GET | `/api/permission/list?pageNum=1&pageSize=10&permissionName=xxx` | 分页查询权限列表 | system:permission:query |
| 权限树 | GET | `/api/permission/tree` | 获取权限树形结构 | - |
| 查询所有 | GET | `/api/permission/all` | 查询所有权限 | - |
| 新增权限 | POST | `/api/permission` | 新增权限 | system:permission:add |
| 更新权限 | PUT | `/api/permission` | 更新权限 | system:permission:edit |
| 删除权限 | DELETE | `/api/permission/{id}` | 删除权限 | system:permission:delete |

## 🔐 认证说明

### Token传递方式
所有需要认证的接口需要在请求头中携带Token：
```
satoken: your_token_value
```

### Postman示例
```
Headers:
  satoken: xxxxx-xxxxx-xxxxx
```

### Axios示例
```javascript
axios.interceptors.request.use(config => {
  config.headers['satoken'] = localStorage.getItem('token');
  return config;
});
```

## 🗄️ 数据库设计

### 核心表结构
- **sys_user**: 用户表
- **sys_role**: 角色表
- **sys_permission**: 权限表
- **sys_user_role**: 用户角色关联表
- **sys_role_permission**: 角色权限关联表

### RBAC权限模型
```
用户 (User) -> 用户角色关联 (User_Role) -> 角色 (Role) -> 角色权限关联 (Role_Permission) -> 权限 (Permission)
```

## ⚙️ 配置说明

### Sa-Token配置
```yaml
sa-token:
  token-name: satoken          # token名称
  timeout: 2592000             # token有效期(30天)
  is-concurrent: true          # 允许同时登录
  is-share: true               # 共享token
  token-style: uuid            # token风格
```

### MyBatis-Plus配置
```yaml
mybatis-plus:
  mapper-locations: classpath*:/mapper/**/*.xml
  type-aliases-package: com.example.entity
  global-config:
    db-config:
      id-type: ASSIGN_ID       # 雪花算法ID
      logic-delete-field: deleted  # 逻辑删除字段
```

## 📝 开发规范

### 命名规范
- **实体类**: 使用数据库表名，如 `User`, `Role`
- **DTO**: 用于接收前端参数，如 `UserDTO`, `LoginDTO`
- **VO**: 用于返回给前端，如 `UserVO`, `LoginVO`
- **Service**: 接口以 `Service` 结尾，实现类以 `ServiceImpl` 结尾
- **Controller**: 以 `Controller` 结尾

### 返回格式
所有接口统一返回 `Result` 对象：
```json
{
  "code": 200,
  "message": "操作成功",
  "data": {},
  "timestamp": 1234567890
}
```

### 异常处理
- 业务异常使用 `BusinessException`
- 全局异常由 `GlobalExceptionHandler` 统一处理

## 🛡️ 安全建议

1. **生产环境配置**
   - 修改默认数据库密码
   - 修改Redis密码
   - 启用HTTPS
   - 关闭Druid监控或加强访问控制

2. **密码安全**
   - 使用SHA256加密存储
   - 建议升级为BCrypt加密

3. **Token安全**
   - 定期更换Token密钥
   - 设置合理的Token过期时间

## 📄 License

MIT License

## 👥 联系方式

如有问题，请提交 Issue 或联系开发者。

---

**祝开发愉快！🎉**
