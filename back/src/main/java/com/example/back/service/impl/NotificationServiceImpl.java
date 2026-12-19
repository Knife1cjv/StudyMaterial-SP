package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.Notification;
import com.exam.mapper.NotificationMapper;
import com.exam.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public boolean addNotification(Notification notification) {
        notification.setIsRead(0);
        return save(notification);
    }

    @Override
    public IPage<Notification> pageUserNotifications(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .orderByDesc(Notification::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public boolean readNotification(Long id) {
        Notification notification = getById(id);
        if (notification == null) {
            return false;
        }
        notification.setIsRead(1);
        return updateById(notification);
    }

    @Override
    public boolean readAll(Long userId) {
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId)
               .eq(Notification::getIsRead, 0);
        Notification notification = new Notification();
        notification.setIsRead(1);
        return update(notification, wrapper);
    }

    @Override
    public Integer countUnread(Long userId) {
        return notificationMapper.countUnread(userId);
    }
}
