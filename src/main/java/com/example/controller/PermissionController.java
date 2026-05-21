package com.example.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.result.Result;
import com.example.dto.PermissionDTO;
import com.example.service.PermissionService;
import com.example.vo.PermissionVO;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 权限 Controller
 */
@Tag(name = "权限管理")
@RestController
@RequestMapping("/permission")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    /**
     * 获取权限详情
     */
    @Operation(summary = "获取权限详情")
    @GetMapping("/{id}")
    public Result<PermissionVO> getPermissionById(@PathVariable Long id) {
        PermissionVO permissionVO = permissionService.getPermissionById(id);
        return Result.success(permissionVO);
    }

    /**
     * 分页查询权限列表
     */
    @Operation(summary = "分页查询权限列表")
    @GetMapping("/list")
    public Result<Page<PermissionVO>> getPermissionList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String permissionName) {
        Page<PermissionVO> page = permissionService.getPermissionList(pageNum, pageSize, permissionName);
        return Result.success(page);
    }

    /**
     * 查询所有权限（树形结构）
     */
    @Operation(summary = "查询所有权限（树形结构）")
    @GetMapping("/tree")
    public Result<List<PermissionVO>> getPermissionTree() {
        List<PermissionVO> tree = permissionService.getPermissionTree();
        return Result.success(tree);
    }

    /**
     * 查询所有权限
     */
    @Operation(summary = "查询所有权限")
    @GetMapping("/all")
    public Result<List<PermissionVO>> getAllPermissions() {
        List<PermissionVO> permissions = permissionService.getAllPermissions();
        return Result.success(permissions);
    }

    /**
     * 新增权限
     */
    @Operation(summary = "新增权限")
    @PostMapping
    public Result<Void> addPermission(@Validated @RequestBody PermissionDTO permissionDTO) {
        permissionService.addPermission(permissionDTO);
        return Result.success("新增成功", null);
    }

    /**
     * 更新权限
     */
    @Operation(summary = "更新权限")
    @PutMapping
    public Result<Void> updatePermission(@Validated @RequestBody PermissionDTO permissionDTO) {
        permissionService.updatePermission(permissionDTO);
        return Result.success("更新成功", null);
    }

    /**
     * 删除权限
     */
    @Operation(summary = "删除权限")
    @DeleteMapping("/{id}")
    public Result<Void> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return Result.success("删除成功", null);
    }
}
