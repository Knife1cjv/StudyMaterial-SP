package com.example.back.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.entity.Notification;
import com.exam.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notification")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    @GetMapping("/list")
    public Result<?> list(@AuthenticationPrincipal LoginUser loginUser,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        IPage<Notification> result = notificationService.pageUserNotifications(loginUser.getUserId(), page, size);
        return Result.success(result);
    }

    @GetMapping("/unread-count")
    public Result<?> unreadCount(@AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.success(0);
        }
        return Result.success(notificationService.countUnread(loginUser.getUserId()));
    }

    @PutMapping("/read/{id}")
    public Result<?> read(@PathVariable Long id) {
        notificationService.readNotification(id);
        return Result.success("已读");
    }

    @PutMapping("/read-all")
    public Result<?> readAll(@AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        notificationService.readAll(loginUser.getUserId());
        return Result.success("全部已读");
    }
}
