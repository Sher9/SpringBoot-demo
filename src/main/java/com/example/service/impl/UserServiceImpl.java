package com.example.service.impl;

import cn.dev33.satoken.secure.SaSecureUtil;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.exception.BusinessException;
import com.example.common.result.ResultCode;
import com.example.dto.LoginDTO;
import com.example.dto.UserDTO;
import com.example.entity.User;
import com.example.entity.UserRole;
import com.example.mapper.UserMapper;
import com.example.mapper.UserRoleMapper;
import com.example.service.UserService;
import com.example.vo.LoginVO;
import com.example.vo.UserVO;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 用户 Service 实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final UserRoleMapper userRoleMapper;

    private static final String USER_CACHE_PREFIX = "user:";
    private static final String USER_LIST_CACHE_PREFIX = "user:list:";
    private static final long USER_CACHE_TTL = 30; // 缓存30分钟

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public LoginVO login(LoginDTO loginDTO) {
        User user = userMapper.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }

        if (!SaSecureUtil.md5(loginDTO.getPassword()).equals(user.getPassword())) {
            throw new BusinessException(ResultCode.LOGIN_ERROR);
        }

        if (user.getStatus() == 0) {
            throw new BusinessException(ResultCode.ACCOUNT_DISABLED);
        }

        StpUtil.login(user.getUserId());

        List<String> permissionCodes = userMapper.selectPermissionCodesByUserId(user.getUserId());
        StpUtil.getSession().set("permissions", permissionCodes);

        LoginVO loginVO = new LoginVO();
        loginVO.setToken(StpUtil.getTokenValue());
        loginVO.setUserId(user.getUserId());
        loginVO.setUsername(user.getUsername());
        loginVO.setNickname(user.getNickname());

        return loginVO;
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        return getUserById(userId);
    }

    @Override
    public UserVO getUserById(Long id) {
        String cacheKey = USER_CACHE_PREFIX + id;

        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("获取用户缓存, id={}", id);
                return objectMapper.readValue(cached, UserVO.class);
            }
        } catch (Exception e) {
            log.warn("读取用户缓存失败, id={}", id, e);
        }

        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        UserVO userVO = convertToVO(user);

        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(userVO), USER_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("设置用户缓存, id={}", id);
        } catch (Exception e) {
            log.warn("设置用户缓存失败, id={}", id, e);
        }

        return userVO;
    }

    @Override
    public Page<UserVO> getUserList(Integer pageNum, Integer pageSize, String username) {
        String cacheKey = USER_LIST_CACHE_PREFIX + pageNum + ":" + pageSize + ":" + (username != null ? username : "");

        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached != null) {
                log.debug("获取用户列表缓存, pageNum={}, pageSize={}", pageNum, pageSize);
                return objectMapper.readValue(cached, Page.class);
            }
        } catch (Exception e) {
            log.warn("读取用户列表缓存失败", e);
        }

        Page<User> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.like(StrUtil.isNotBlank(username), User::getUsername, username)
                .orderByDesc(User::getCreateTime);

        Page<User> userPage = userMapper.selectPage(page, queryWrapper);

        Page<UserVO> voPage = new Page<>(userPage.getCurrent(), userPage.getSize(), userPage.getTotal());
        List<UserVO> voList = userPage.getRecords().stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        voPage.setRecords(voList);

        try {
            redisTemplate.opsForValue().set(cacheKey, objectMapper.writeValueAsString(voPage), USER_CACHE_TTL, TimeUnit.MINUTES);
            log.debug("设置用户列表缓存, pageNum={}, pageSize={}", pageNum, pageSize);
        } catch (Exception e) {
            log.warn("设置用户列表缓存失败", e);
        }

        return voPage;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void addUser(UserDTO userDTO) {
        User existUser = userMapper.selectByUsername(userDTO.getUsername());
        if (existUser != null) {
            throw new BusinessException(ResultCode.USER_EXIST);
        }

        User user = new User();
        BeanUtil.copyProperties(userDTO, user);
        user.setPassword(SaSecureUtil.sha256(userDTO.getPassword()));
        user.setStatus(1);

        userMapper.insert(user);

        clearUserListCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserDTO userDTO) {
        User user = userMapper.selectById(userDTO.getId());
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        if (!user.getUsername().equals(userDTO.getUsername())) {
            User existUser = userMapper.selectByUsername(userDTO.getUsername());
            if (existUser != null) {
                throw new BusinessException(ResultCode.USER_EXIST);
            }
        }

        BeanUtil.copyProperties(userDTO, user);

        if (StrUtil.isNotBlank(userDTO.getPassword())) {
            user.setPassword(SaSecureUtil.sha256(userDTO.getPassword()));
        }

        userMapper.updateById(user);

        clearUserCache(userDTO.getId());
        clearUserListCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        userMapper.deleteById(id);
        userRoleMapper.deleteByUserId(id);

        clearUserCache(id);
        clearUserListCache();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND, "用户不存在");
        }

        userRoleMapper.deleteByUserId(userId);

        if (CollUtil.isNotEmpty(roleIds)) {
            List<UserRole> userRoles = roleIds.stream()
                    .map(roleId -> {
                        UserRole userRole = new UserRole();
                        userRole.setUserId(userId);
                        userRole.setRoleId(roleId);
                        return userRole;
                    })
                    .collect(Collectors.toList());

            userRoles.forEach(userRoleMapper::insert);
        }

        List<String> permissionCodes = userMapper.selectPermissionCodesByUserId(userId);
        StpUtil.getSession().set("permissions", permissionCodes);

        clearUserCache(userId);
    }

    @Override
    public List<Long> getUserRoleIds(Long userId) {
        return userMapper.selectRoleIdsByUserId(userId);
    }

    @Async("taskExecutor")
    public void clearUserCacheAsync(Long userId) {
        try {
            redisTemplate.delete(USER_CACHE_PREFIX + userId);
            log.debug("异步清除用户缓存, id={}", userId);
        } catch (Exception e) {
            log.warn("异步清除用户缓存失败, id={}", userId, e);
        }
    }

    private void clearUserCache(Long userId) {
        try {
            redisTemplate.delete(USER_CACHE_PREFIX + userId);
            log.debug("清除用户缓存, id={}", userId);
        } catch (Exception e) {
            log.warn("清除用户缓存失败, id={}", userId, e);
        }
    }

    private void clearUserListCache() {
        try {
            Set<String> keys = redisTemplate.keys(USER_LIST_CACHE_PREFIX + "*");
            if (keys != null && !keys.isEmpty()) {
                redisTemplate.delete(keys);
                log.debug("清除用户列表缓存, 数量={}", keys.size());
            }
        } catch (Exception e) {
            log.warn("清除用户列表缓存失败", e);
        }
    }

    private UserVO convertToVO(User user) {
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        return vo;
    }
}
