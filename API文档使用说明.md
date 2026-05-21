# API接口文档使用说明

## 📚 文档访问

项目启动后，可以通过以下地址访问API文档：

### Knife4j文档（推荐）
```
http://localhost:8080/api/doc.html
```

**特点：**
- 🎨 界面美观，功能强大
- 📝 支持在线调试
- 🔐 支持Token全局配置
- 📥 支持导出Markdown、HTML、Word等格式
- 💻 支持生成前端代码



## 🔐 配置Token

由于系统使用Sa-Token进行认证，访问受保护的接口需要先配置Token：

### 在Knife4j中配置Token

1. 打开文档页面：http://localhost:8080/api/doc.html
2. 点击右上角 **"全局参数设置"** 按钮
3. 添加参数：
   - **参数名称**: `satoken`
   - **参数类型**: `header`
   - **参数值**: 登录后获取的Token
4. 点击 **"确定"** 保存

### 获取Token

1. 先调用 **登录接口** (`/auth/login`)
2. 在响应中会返回Token：
```json
{
  "code": 200,
  "message": "登录成功",
  "data": {
    "token": "xxxxx-xxxxx-xxxxx",
    "userId": 1,
    "username": "admin",
    "nickname": "超级管理员"
  }
}
```
3. 复制 `token` 字段值，配置到全局参数中

## 📖 接口分组

文档按功能模块分组：

### 1. 认证管理 (AuthController)
- 用户登录
- 用户登出
- 获取当前用户信息

### 2. 用户管理 (UserController)
- 获取用户详情
- 分页查询用户列表
- 新增用户
- 更新用户
- 删除用户
- 为用户分配角色
- 获取用户的角色ID列表

### 3. 角色管理 (RoleController)
- 获取角色详情
- 分页查询角色列表
- 查询所有角色
- 新增角色
- 更新角色
- 删除角色
- 为角色分配权限
- 获取角色的权限ID列表

### 4. 权限管理 (PermissionController)
- 获取权限详情
- 分页查询权限列表
- 查询所有权限（树形结构）
- 查询所有权限
- 新增权限
- 更新权限
- 删除权限

## 🔧 在线调试步骤

### 示例：创建新用户

1. **找到接口**
   - 展开 **"用户管理"** 分组
   - 找到 **"新增用户"** 接口

2. **填写参数**
   ```json
   {
     "username": "testuser",
     "password": "test123",
     "nickname": "测试用户",
     "email": "test@example.com",
     "phone": "13800138000",
     "status": 1
   }
   ```

3. **发送请求**
   - 点击 **"发送"** 按钮

4. **查看响应**
   ```json
   {
     "code": 200,
     "message": "新增成功",
     "data": null,
     "timestamp": 1234567890
   }
   ```

## 📋 常用操作

### 1. 测试完整流程

**流程：** 登录 → 获取Token → 配置Token → 调用其他接口

1. 调用 `/auth/login` 获取Token
2. 配置Token到全局参数
3. 调用其他接口（如查询用户列表）

### 2. 导出文档

在Knife4j页面：
1. 点击左侧 **"文档管理"**
2. 选择导出格式：
   - Markdown
   - HTML
   - Word
   - OpenAPI JSON

### 3. 生成前端代码

Knife4j支持生成多种前端代码：
1. 点击接口右侧的 **"</>"** 图标
2. 选择生成语言：
   - JavaScript (Axios)
   - TypeScript
   - Vue
   - React

## ⚠️ 注意事项

### 1. 接口路径
所有接口都需要加上上下文路径 `/api`，例如：
- 完整路径：`http://localhost:8080/api/auth/login`
- 文档中显示：`/auth/login`

### 2. Token有效期
- 默认Token有效期：30天
- 如果Token过期，需要重新登录

### 3. 参数校验
部分接口有参数校验，注意查看必填字段：
- 登录接口：username、password 必填
- 新增用户：username 必填
- 新增角色：roleName、roleCode 必填

### 4. 分页参数
分页接口默认参数：
- `pageNum`: 页码，默认1
- `pageSize`: 每页条数，默认10

### 5. 日期格式
返回的日期格式为：`yyyy-MM-dd HH:mm:ss`

## 🎯 快速测试

### 测试账号
```
用户名: admin
密码: admin123
```

### 快速测试步骤

1. **登录**
   ```
   POST /api/auth/login
   {
     "username": "admin",
     "password": "admin123"
   }
   ```

2. **复制Token**
   从响应中复制 `data.token`

3. **配置Token**
   在Knife4j全局参数中添加 `satoken`

4. **查询用户列表**
   ```
   GET /api/user/list?pageNum=1&pageSize=10
   ```

## 📞 问题反馈

如遇到文档相关问题，请：
1. 检查服务是否正常启动
2. 确认访问路径是否正确
3. 查看控制台日志
4. 提交Issue

---

**祝您使用愉快！** 🎉
