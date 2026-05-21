package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.dto.PermissionDTO;
import com.example.vo.PermissionVO;

import java.util.List;

/**
 * 权限 Service 接口
 */
public interface PermissionService {

    /**
     * 根据ID获取权限
     */
    PermissionVO getPermissionById(Long id);

    /**
     * 分页查询权限列表
     */
    Page<PermissionVO> getPermissionList(Integer pageNum, Integer pageSize, String permissionName);

    /**
     * 新增权限
     */
    void addPermission(PermissionDTO permissionDTO);

    /**
     * 更新权限
     */
    void updatePermission(PermissionDTO permissionDTO);

    /**
     * 删除权限
     */
    void deletePermission(Long id);

    /**
     * 查询所有权限（树形结构）
     */
    List<PermissionVO> getPermissionTree();

    /**
     * 查询所有正常状态的权限
     */
    List<PermissionVO> getAllPermissions();
}
