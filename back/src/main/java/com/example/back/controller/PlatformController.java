package com.example.back.controller;

import com.exam.common.Result;
import com.exam.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/platform")
public class PlatformController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private DownloadRecordService downloadRecordService;

    @Autowired
    private CommentService commentService;

    @GetMapping("/overview")
    public Result<?> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("materialStats", materialService.getStatistics());
        data.put("userStats", sysUserService.getStatistics());
        data.put("downloadStats", downloadRecordService.getStatistics());
        data.put("commentStats", commentService.getStatistics());
        return Result.success(data);
    }

    @GetMapping("/target-years")
    public Result<?> targetYears() {
        List<Integer> years = materialService.listTargetYears();
        return Result.success(years);
    }
}
