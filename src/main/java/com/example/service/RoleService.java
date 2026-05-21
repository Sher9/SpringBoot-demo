package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.dto.RoleDTO;
import com.example.vo.RoleVO;

import java.util.List;

/**
 * 角色 Service 接口
 */
public interface RoleService {

    /**
     * 根据ID获取角色
     */
    RoleVO getRoleById(Long id);

    /**
     * 分页查询角色列表
     */
    Page<RoleVO> getRoleList(Integer pageNum, Integer pageSize, String roleName);

    /**
     * 新增角色
     */
    void addRole(RoleDTO roleDTO);

    /**
     * 更新角色
     */
    void updateRole(RoleDTO roleDTO);

    /**
     * 删除角色
     */
    void deleteRole(Long id);

    /**
     * 为角色分配权限
     */
    void assignPermissions(Long roleId, List<Long> permissionIds);

    /**
     * 获取角色的权限ID列表
     */
    List<Long> getRolePermissionIds(Long roleId);

    /**
     * 查询所有正常状态的角色
     */
    List<RoleVO> getAllRoles();
}
