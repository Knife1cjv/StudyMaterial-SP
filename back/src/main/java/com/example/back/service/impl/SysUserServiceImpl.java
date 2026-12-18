package com.example.back.service.impl;

import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.SysUser;
import com.exam.mapper.SysUserMapper;
import com.exam.service.SysConfigService;
import com.exam.service.SysUserService;
import cn.hutool.core.util.StrUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private SysConfigService configService;

    @Override
    public SysUser findByUsername(String username) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        return getOne(wrapper);
    }

    @Override
    public boolean register(SysUser user) {
        SysUser existing = findByUsername(user.getUsername());
        if (existing != null) {
            return false;
        }
        user.setPassword(DigestUtil.md5Hex(user.getPassword()));
        user.setRole(0);
        user.setStatus(1);
        user.setPoints(configService.getIntValue("register_points", 0));
        user.setUploadCount(0);
        user.setDownloadCount(0);
        if (StrUtil.isBlank(user.getAvatar())) {
            String defaultAvatar = configService.getConfigValue("default_avatar");
            if (StrUtil.isNotBlank(defaultAvatar)) {
                user.setAvatar(defaultAvatar);
            }
        }
        return save(user);
    }

    @Override
    public boolean updateProfile(SysUser user) {
        SysUser existing = getById(user.getId());
        if (existing == null) {
            return false;
        }
        existing.setRealName(user.getRealName());
        existing.setEmail(user.getEmail());
        existing.setPhone(user.getPhone());
        if (user.getAvatar() != null) {
            if (user.getAvatar().startsWith("http://") || user.getAvatar().startsWith("https://")) {
                return false;
            }
            existing.setAvatar(user.getAvatar());
        }
        existing.setGender(user.getGender());
        existing.setSchool(user.getSchool());
        existing.setMajor(user.getMajor());
        existing.setTargetYear(user.getTargetYear());
        existing.setTargetSchool(user.getTargetSchool());
        existing.setTargetMajor(user.getTargetMajor());
        existing.setBio(user.getBio());
        return updateById(existing);
    }

    @Override
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        SysUser existing = getById(userId);
        if (existing == null) {
            return false;
        }
        if (!existing.getPassword().equals(DigestUtil.md5Hex(oldPassword))) {
            return false;
        }
        existing.setPassword(DigestUtil.md5Hex(newPassword));
        return updateById(existing);
    }

    @Override
    public IPage<SysUser> pageUsers(Integer page, Integer size, String keyword, Integer role, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getEmail, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (role != null) {
            wrapper.eq(SysUser::getRole, role);
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalUsers", count());
        stats.put("totalStudents", sysUserMapper.countStudents());
        stats.put("totalAuditors", sysUserMapper.countAuditors());
        return stats;
    }

    @Override
    public boolean toggleStatus(Long userId) {
        SysUser user = getById(userId);
        if (user == null) {
            return false;
        }
        user.setStatus(user.getStatus() == 1 ? 0 : 1);
        return updateById(user);
    }
}
