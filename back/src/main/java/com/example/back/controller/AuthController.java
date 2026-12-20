package com.example.back.controller;

import cn.hutool.crypto.digest.DigestUtil;
import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.config.JwtUtil;
import com.exam.entity.SysUser;
import com.exam.service.SysUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/login")
    public Result<?> login(@RequestBody Map<String, String> loginForm) {
        String username = loginForm.get("username");
        String password = loginForm.get("password");
        SysUser user = sysUserService.findByUsername(username);
        if (user == null) {
            return Result.error("用户名或密码错误");
        }
        if (!user.getPassword().equals(DigestUtil.md5Hex(password))) {
            return Result.error("用户名或密码错误");
        }
        if (user.getStatus() == 0) {
            return Result.error("账号已被禁用");
        }
        String token = jwtUtil.generateToken(user.getUsername(), user.getId(), user.getRole());
        Map<String, Object> data = new HashMap<>();
        data.put("token", token);
        data.put("user", user);
        return Result.success(data);
    }

    @PostMapping("/register")
    public Result<?> register(@RequestBody SysUser user) {
        if (user.getUsername() == null || user.getUsername().isEmpty()) {
            return Result.error("用户名不能为空");
        }
        if (user.getPassword() == null || user.getPassword().trim().isEmpty()) {
            return Result.error("密码不能为空");
        }
        if (user.getPassword().length() < 6) {
            return Result.error("密码至少6位");
        }
        boolean success = sysUserService.register(user);
        if (success) {
            return Result.success("注册成功");
        }
        return Result.error("用户名已存在");
    }

    @GetMapping("/info")
    public Result<?> getUserInfo(@AuthenticationPrincipal LoginUser loginUser) {
        SysUser user = sysUserService.getById(loginUser.getUserId());
        return Result.success(user);
    }

    @PutMapping("/profile")
    public Result<?> updateProfile(@AuthenticationPrincipal LoginUser loginUser, @RequestBody SysUser user) {
        user.setId(loginUser.getUserId());
        boolean success = sysUserService.updateProfile(user);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败");
    }

    @PutMapping("/password")
    public Result<?> updatePassword(@AuthenticationPrincipal LoginUser loginUser,
                                   @RequestBody Map<String, String> form) {
        String oldPassword = form.get("oldPassword");
        String newPassword = form.get("newPassword");
        if (oldPassword == null || newPassword == null) {
            return Result.error("密码不能为空");
        }
        boolean success = sysUserService.updatePassword(loginUser.getUserId(), oldPassword, newPassword);
        if (success) {
            return Result.success("密码修改成功");
        }
        return Result.error("原密码错误");
    }
}
