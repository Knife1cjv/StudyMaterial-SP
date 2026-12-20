package com.example.back.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.entity.Announcement;
import com.exam.service.AnnouncementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/announcement")
public class AnnouncementController {

    @Autowired
    private AnnouncementService announcementService;

    @GetMapping("/list")
    public Result<?> list(@RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size) {
        IPage<Announcement> result = announcementService.pageAnnouncements(page, size, 1);
        return Result.success(result);
    }

    @GetMapping("/detail/{id}")
    public Result<?> detail(@PathVariable Long id) {
        Announcement announcement = announcementService.getDetail(id);
        if (announcement == null) {
            return Result.error("公告不存在");
        }
        return Result.success(announcement);
    }
}
