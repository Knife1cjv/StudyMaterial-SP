package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.Announcement;
import com.exam.entity.SysUser;
import com.exam.mapper.AnnouncementMapper;
import com.exam.mapper.SysUserMapper;
import com.exam.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class AnnouncementServiceImpl extends ServiceImpl<AnnouncementMapper, Announcement> implements AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public IPage<Announcement> pageAnnouncements(Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Announcement::getStatus, status);
        }
        wrapper.orderByDesc(Announcement::getIsTop).orderByDesc(Announcement::getCreateTime);
        IPage<Announcement> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(a -> {
            if (a.getAuthorId() != null) {
                a.setAuthor(userMapper.selectById(a.getAuthorId()));
            }
        });
        return result;
    }

    @Override
    public Announcement getDetail(Long id) {
        Announcement announcement = getById(id);
        if (announcement != null) {
            announcement.setViewCount(announcement.getViewCount() + 1);
            updateById(announcement);
            if (announcement.getAuthorId() != null) {
                announcement.setAuthor(userMapper.selectById(announcement.getAuthorId()));
            }
        }
        return announcement;
    }
}
