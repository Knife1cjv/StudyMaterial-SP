package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.Notification;

public interface NotificationService extends IService<Notification> {

    boolean addNotification(Notification notification);

    IPage<Notification> pageUserNotifications(Long userId, Integer page, Integer size);

    boolean readNotification(Long id);

    boolean readAll(Long userId);

    Integer countUnread(Long userId);
}
