package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.SysUser;

import java.util.Map;

public interface SysUserService extends IService<SysUser> {

    SysUser findByUsername(String username);

    boolean register(SysUser user);

    boolean updateProfile(SysUser user);

    boolean updatePassword(Long userId, String oldPassword, String newPassword);

    IPage<SysUser> pageUsers(Integer page, Integer size, String keyword, Integer role, Integer status);

    Map<String, Object> getStatistics();

    boolean toggleStatus(Long userId);
}
