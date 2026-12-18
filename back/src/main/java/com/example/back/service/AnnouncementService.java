package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.Announcement;

public interface AnnouncementService extends IService<Announcement> {

    IPage<Announcement> pageAnnouncements(Integer page, Integer size, Integer status);

    Announcement getDetail(Long id);
}
