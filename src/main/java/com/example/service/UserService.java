package com.example.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.dto.LoginDTO;
import com.example.dto.UserDTO;
import com.example.vo.LoginVO;
import com.example.vo.UserVO;

import java.util.List;

/**
 * 用户 Service 接口
 */
public interface UserService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 用户登出
     */
    void logout();

    /**
     * 获取当前用户信息
     */
    UserVO getCurrentUser();

    /**
     * 根据ID获取用户
     */
    UserVO getUserById(Long id);

    /**
     * 分页查询用户列表
     */
    Page<UserVO> getUserList(Integer pageNum, Integer pageSize, String username);

    /**
     * 新增用户
     */
    void addUser(UserDTO userDTO);

    /**
     * 更新用户
     */
    void updateUser(UserDTO userDTO);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 为用户分配角色
     */
    void assignRoles(Long userId, List<Long> roleIds);

    /**
     * 获取用户的角色ID列表
     */
    List<Long> getUserRoleIds(Long userId);
}
