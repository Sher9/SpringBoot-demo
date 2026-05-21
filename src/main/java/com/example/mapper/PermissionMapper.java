package com.example.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.entity.Permission;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 权限 Mapper 接口
 */
@Mapper
public interface PermissionMapper extends BaseMapper<Permission> {

    /**
     * 根据权限编码查询权限
     */
    @Select("SELECT * FROM sys_permission WHERE permission_code = #{permissionCode} AND deleted = 0")
    Permission selectByPermissionCode(@Param("permissionCode") String permissionCode);

    /**
     * 查询父级权限
     */
    @Select("SELECT * FROM sys_permission WHERE parent_id = 0 AND deleted = 0 ORDER BY sort ASC")
    List<Permission> selectParentPermissions();

    /**
     * 查询子级权限
     */
    @Select("SELECT * FROM sys_permission WHERE parent_id = #{parentId} AND deleted = 0 ORDER BY sort ASC")
    List<Permission> selectChildPermissions(@Param("parentId") Long parentId);
}
