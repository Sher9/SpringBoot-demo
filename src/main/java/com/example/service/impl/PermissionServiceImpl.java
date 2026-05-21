package com.example.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.exception.BusinessException;
import com.example.common.result.ResultCode;
import com.example.dto.PermissionDTO;
import com.example.entity.Permission;
import com.example.mapper.PermissionMapper;
import com.example.mapper.RolePermissionMapper;
import com.example.service.PermissionService;
import com.example.vo.PermissionVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 权限 Service 实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionMapper permissionMapper;
    private final RolePermissionMapper rolePermissionMapper;

    @Override
    public PermissionVO getPermissionById(Long id) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "权限不存在");
        }
        return convertToVO(permission);
    }

    @Override
    public Page<PermissionVO> getPermissionList(Integer pageNum, Integer pageSize, String permissionName) {
        Page<Permission> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(permissionName), Permission::getPermissionName, permissionName)
                .orderByAsc(Permission::getSort);
        
        Page<Permission> permissionPage = permissionMapper.selectPage(page, queryWrapper);
        
        // 转换为VO
        Page<PermissionVO> voPage = new Page<>(permissionPage.getCurrent(), permissionPage.getSize(), permissionPage.getTotal());
        List<PermissionVO> voList = permissionPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);
        
        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addPermission(PermissionDTO permissionDTO) {
        // 检查权限编码是否存在
        Permission existPermission = permissionMapper.selectByPermissionCode(permissionDTO.getPermissionCode());
        if (existPermission != null) {
            throw new BusinessException(ResultCode.FAIL, "权限编码已存在");
        }

        Permission permission = new Permission();
        BeanUtil.copyProperties(permissionDTO, permission);
        permission.setStatus(1);
        
        permissionMapper.insert(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updatePermission(PermissionDTO permissionDTO) {
        Permission permission = permissionMapper.selectById(permissionDTO.getId());
        if (permission == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "权限不存在");
        }

        // 如果修改了权限编码，检查是否重复
        if (!permission.getPermissionCode().equals(permissionDTO.getPermissionCode())) {
            Permission existPermission = permissionMapper.selectByPermissionCode(permissionDTO.getPermissionCode());
            if (existPermission != null) {
                throw new BusinessException(ResultCode.FAIL, "权限编码已存在");
            }
        }

        BeanUtil.copyProperties(permissionDTO, permission);
        permissionMapper.updateById(permission);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deletePermission(Long id) {
        Permission permission = permissionMapper.selectById(id);
        if (permission == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "权限不存在");
        }

        // 检查是否有子权限
        List<Permission> childPermissions = permissionMapper.selectChildPermissions(id);
        if (!childPermissions.isEmpty()) {
            throw new BusinessException(ResultCode.FAIL, "存在子权限，无法删除");
        }

        // 删除权限
        permissionMapper.deleteById(id);
        // 删除角色权限关联
        rolePermissionMapper.deleteByPermissionId(id);
    }

    @Override
    public List<PermissionVO> getPermissionTree() {
        // 查询所有父级权限
        List<Permission> parentPermissions = permissionMapper.selectParentPermissions();
        
        // 构建树形结构
        List<PermissionVO> tree = new ArrayList<>();
        for (Permission parent : parentPermissions) {
            PermissionVO parentVO = convertToVO(parent);
            // 查询子级权限
            List<Permission> childPermissions = permissionMapper.selectChildPermissions(parent.getId());
            List<PermissionVO> childVOs = childPermissions.stream()
                    .map(this::convertToVO)
                    .collect(Collectors.toList());
            parentVO.setChildren(childVOs);
            tree.add(parentVO);
        }
        
        return tree;
    }

    @Override
    public List<PermissionVO> getAllPermissions() {
        LambdaQueryWrapper<Permission> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Permission::getStatus, 1)
                .orderByAsc(Permission::getSort);
        
        List<Permission> permissionList = permissionMapper.selectList(queryWrapper);
        return permissionList.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
    }

    /**
     * 实体转VO
     */
    private PermissionVO convertToVO(Permission permission) {
        PermissionVO vo = new PermissionVO();
        BeanUtil.copyProperties(permission, vo);
        return vo;
    }
}
