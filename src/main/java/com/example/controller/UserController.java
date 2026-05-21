package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.annotation.DistributedLock;
import com.example.annotation.RateLimit;
import com.example.common.result.Result;
import com.example.dto.UserDTO;
import com.example.service.UserService;
import com.example.vo.UserVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 用户 Controller
 */
@Tag(name = "用户管理")
@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    /**
     * 获取用户详情
     */
    @RateLimit(time = 60, count = 100)
    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<UserVO> getUserById(@PathVariable Long id) {
        UserVO userVO = userService.getUserById(id);
        return Result.success(userVO);
    }

    /**
     * 分页查询用户列表
     */
    @RateLimit(time = 60, count = 50)
    @Operation(summary = "分页查询用户列表")
    @GetMapping("/list")
    public Result<Page<UserVO>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username) {
        Page<UserVO> page = userService.getUserList(pageNum, pageSize, username);
        return Result.success(page);
    }

    /**
     * 新增用户
     */
    @RateLimit(time = 60, count = 20)
    @Operation(summary = "新增用户")
    @PostMapping
    public Result<Void> addUser(@Validated @RequestBody UserDTO userDTO) {
        userService.addUser(userDTO);
        return Result.success("新增成功", null);
    }

    /**
     * 更新用户
     */
    @RateLimit(time = 60, count = 30)
    @Operation(summary = "更新用户")
    @PutMapping
    public Result<Void> updateUser(@Validated @RequestBody UserDTO userDTO) {
        userService.updateUser(userDTO);
        return Result.success("更新成功", null);
    }

    /**
     * 删除用户
     */
    @RateLimit(time = 60, count = 20)
    @Operation(summary = "删除用户")
    @DeleteMapping("/{id}")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success("删除成功", null);
    }

    /**
     * 为用户分配角色
     */
    @DistributedLock(keyPrefix = "user:assignRoles", keyIndex = 1, waitTime = 5, leaseTime = 30)
    @RateLimit(time = 60, count = 30)
    @Operation(summary = "为用户分配角色")
    @PostMapping("/assignRoles/{userId}")
    public Result<Void> assignRoles(@PathVariable Long userId, @RequestBody List<Long> roleIds) {
        userService.assignRoles(userId, roleIds);
        return Result.success("分配成功", null);
    }

    /**
     * 获取用户的角色ID列表
     */
    @RateLimit(time = 60, count = 100)
    @Operation(summary = "获取用户的角色ID列表")
    @GetMapping("/roleIds/{userId}")
    public Result<List<Long>> getUserRoleIds(@PathVariable Long userId) {
        List<Long> roleIds = userService.getUserRoleIds(userId);
        return Result.success(roleIds);
    }

    /**
     * 异步获取用户详情（示例）
     */
    @Async("taskExecutor")
    @Operation(summary = "异步获取用户详情")
    @GetMapping("/async/{id}")
    public CompletableFuture<Result<UserVO>> getUserByIdAsync(@PathVariable Long id) {
        return CompletableFuture.supplyAsync(() -> {
            UserVO userVO = userService.getUserById(id);
            return Result.success(userVO);
        });
    }
}
