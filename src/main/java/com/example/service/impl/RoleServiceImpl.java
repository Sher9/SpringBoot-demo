package com.example.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.exception.BusinessException;
import com.example.common.result.ResultCode;
import com.example.dto.RoleDTO;
import com.example.entity.Role;
import com.example.entity.RolePermission;
import com.example.mapper.RoleMapper;
import com.example.mapper.RolePermissionMapper;
import com.example.service.RoleService;
import com.example.vo.RoleVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 角色 Service 实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleMapper roleMapper;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public RoleVO getRoleById(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }
        return convertToVO(role);
    }

    @Override
    public Page<RoleVO> getRoleList(Integer pageNum, Integer pageSize, String roleName) {
        Page<Role> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(roleName), Role::getRoleName, roleName)
                .orderByDesc(Role::getCreateTime);
        
        Page<Role> rolePage = roleMapper.selectPage(page, queryWrapper);
        
        // 转换为VO
        Page<RoleVO> voPage = new Page<>(rolePage.getCurrent(), rolePage.getSize(), rolePage.getTotal());
        List<RoleVO> voList = rolePage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addRole(RoleDTO roleDTO) {
        // 检查角色编码是否存在
        Role existRole = roleMapper.selectByRoleCode(roleDTO.getRoleCode());
        if (existRole != null) {
            throw new BusinessException(ResultCode.FAIL, "角色编码已存在");
        }

        Role role = new Role();
        BeanUtil.copyProperties(roleDTO, role);
        role.setStatus(1);
        
        roleMapper.insert(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateRole(RoleDTO roleDTO) {
        Role role = roleMapper.selectById(roleDTO.getId());
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }

        // 如果修改了角色编码，检查是否重复
        if (!role.getRoleCode().equals(roleDTO.getRoleCode())) {
            Role existRole = roleMapper.selectByRoleCode(roleDTO.getRoleCode());
            if (existRole != null) {
                throw new BusinessException(ResultCode.FAIL, "角色编码已存在");
            }
        }

        BeanUtil.copyProperties(roleDTO, role);
        roleMapper.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long id) {
        Role role = roleMapper.selectById(id);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }

        // 删除角色
        roleMapper.deleteById(id);
        // 删除角色权限关联
        rolePermissionMapper.deleteByRoleId(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignPermissions(Long roleId, List<Long> permissionIds) {
        Role role = roleMapper.selectById(roleId);
        if (role == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "角色不存在");
        }

        // 先删除旧的权限关联
        rolePermissionMapper.deleteByRoleId(roleId);

        // 添加新的权限关联
        if (CollUtil.isNotEmpty(permissionIds)) {
            List<RolePermission> rolePermissions = permissionIds.stream()
                    .map(permissionId -> {
                        RolePermission rolePermission = new RolePermission();
                        rolePermission.setRoleId(roleId);
                        rolePermission.setPermissionId(permissionId);
                        return rolePermission;
                    })
                    .collect(Collectors.toList());
            
            rolePermissions.forEach(rolePermissionMapper::insert);
        }
    }

    @Override
    public List<Long> getRolePermissionIds(Long roleId) {
        return roleMapper.selectPermissionIdsByRoleId(roleId);
    }

    @Override
    public List<RoleVO> getAllRoles() {
        LambdaQueryWrapper<Role> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Role::getStatus, 1)
                .orderByAsc(Role::getRoleName);
        
        List<Role> roleList = roleMapper.selectList(queryWrapper);
        return roleList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 实体转VO
     */
    private RoleVO convertToVO(Role role) {
        RoleVO vo = new RoleVO();
        BeanUtil.copyProperties(role, vo);
        return vo;
    }
}
