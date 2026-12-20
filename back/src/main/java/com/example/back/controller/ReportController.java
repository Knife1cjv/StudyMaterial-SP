package com.example.back.controller;

import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.entity.Report;
import com.exam.service.ReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/report")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/add")
    public Result<?> add(@AuthenticationPrincipal LoginUser loginUser,
                         @RequestBody Report report) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        if (report.getTargetType() == null || report.getTargetId() == null) {
            return Result.error("举报对象无效");
        }
        if (report.getReason() == null || report.getReason().trim().isEmpty()) {
            return Result.error("请选择或填写举报原因");
        }
        report.setReporterId(loginUser.getUserId());
        if (reportService.addReport(report)) {
            return Result.success("举报已提交，我们会尽快处理");
        }
        return Result.error("提交失败");
    }
}
