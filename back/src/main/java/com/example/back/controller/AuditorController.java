package com.example.back.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.exam.common.LoginUser;
import com.exam.common.RequestUtils;
import com.exam.common.Result;
import com.exam.entity.*;
import com.exam.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auditor")
@PreAuthorize("hasAnyRole('AUDITOR', 'ADMIN')")
public class AuditorController {

    @Autowired
    private MaterialService materialService;

    @Autowired
    private MaterialCategoryService categoryService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private WorkLogService workLogService;

    @Autowired
    private NotificationService notificationService;

    // 工作台
    @GetMapping("/dashboard")
    public Result<?> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("pendingMaterials", materialService.getStatistics().get("pendingMaterials"));
        data.put("reportStats", reportService.getStatistics());
        data.put("feedbackStats", feedbackService.getStatistics());
        return Result.success(data);
    }

    // 资料审核
    @GetMapping("/materials")
    public Result<?> materials(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Long categoryId,
                              @RequestParam(required = false) Integer status) {
        return Result.success(materialService.pageMaterials(page, size, keyword, categoryId, null, status, null));
    }

    @GetMapping("/material/{id}")
    public Result<?> materialDetail(@PathVariable Long id) {
        Material material = materialService.getDetail(id);
        if (material == null) {
            return Result.error("资料不存在");
        }
        return Result.success(material);
    }

    @PutMapping("/material/{id}/audit")
    public Result<?> auditMaterial(@PathVariable Long id,
                                  @RequestBody Map<String, Object> form,
                                  @AuthenticationPrincipal LoginUser loginUser) {
        Integer status = RequestUtils.getInteger(form, "status");
        String remark = RequestUtils.getString(form, "remark");
        if (status == null) {
            return Result.error("审核状态无效");
        }
        boolean success = materialService.auditMaterial(id, status, remark, loginUser.getUserId());
        if (success) {
            Material material = materialService.getById(id);
            Notification notification = new Notification();
            notification.setUserId(material.getUserId());
            notification.setType(2);
            notification.setRelatedId(id);
            if (status == 1) {
                notification.setTitle("资料审核通过");
                notification.setContent("您上传的资料《" + material.getTitle() + "》已通过审核，已上架到资料库。");
            } else {
                notification.setTitle("资料审核未通过");
                notification.setContent("您上传的资料《" + material.getTitle() + "》未通过审核，原因：" + remark);
            }
            notificationService.addNotification(notification);
            return Result.success("审核成功");
        }
        return Result.error("审核失败");
    }

    // 分类管理
    @GetMapping("/categories")
    public Result<?> categories() {
        return Result.success(categoryService.list());
    }

    @GetMapping("/categories/page")
    public Result<?> categoriesPage(@RequestParam(defaultValue = "1") Integer page,
                                    @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(categoryService.pageCategories(page, size));
    }

    @PostMapping("/category")
    public Result<?> addCategory(@RequestBody MaterialCategory category) {
        categoryService.addCategory(category);
        return Result.success("添加成功");
    }

    @PutMapping("/category/{id}")
    public Result<?> updateCategory(@PathVariable Long id,
                                   @RequestBody MaterialCategory category) {
        category.setId(id);
        categoryService.updateCategory(category);
        return Result.success("更新成功");
    }

    @DeleteMapping("/category/{id}")
    public Result<?> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return Result.success("删除成功");
    }

    // 举报处理
    @GetMapping("/reports")
    public Result<?> reports(@RequestParam(defaultValue = "1") Integer page,
                           @RequestParam(defaultValue = "10") Integer size,
                           @RequestParam(required = false) Integer status) {
        return Result.success(reportService.pageReports(page, size, status));
    }

    @PutMapping("/report/{id}/handle")
    public Result<?> handleReport(@PathVariable Long id,
                                 @RequestBody Map<String, Object> form,
                                 @AuthenticationPrincipal LoginUser loginUser) {
        Integer status = RequestUtils.getInteger(form, "status");
        String remark = RequestUtils.getString(form, "remark");
        Integer action = RequestUtils.getInteger(form, "action");
        if (status == null) {
            return Result.error("处理状态无效");
        }
        if (action == null) {
            action = 0;
        }
        if (action < 0 || action > 2) {
            return Result.error("处置方式无效");
        }
        Report report = reportService.getById(id);
        if (report == null) {
            return Result.error("举报不存在");
        }
        boolean handled = reportService.handleReport(id, status, remark, loginUser.getUserId(), action);
        if (!handled) {
            return Result.error("处理失败");
        }
        Notification notification = new Notification();
        notification.setUserId(report.getReporterId());
        notification.setType(1);
        notification.setRelatedId(id);
        if (status == 1) {
            notification.setTitle("举报处理完成");
            notification.setContent("您提交的举报已处理。" + (remark != null && !remark.isEmpty() ? "备注：" + remark : ""));
        } else {
            notification.setTitle("举报处理结果");
            notification.setContent("您提交的举报已驳回。" + (remark != null && !remark.isEmpty() ? "原因：" + remark : ""));
        }
        notificationService.addNotification(notification);
        return Result.success("处理成功");
    }

    // 数据统计
    @GetMapping("/statistics")
    public Result<?> statistics() {
        Map<String, Object> data = new HashMap<>();
        data.put("materialStats", materialService.getStatistics());
        data.put("categoryStats", materialService.getCategoryStats());
        return Result.success(data);
    }

    // 消息管理
    @GetMapping("/notifications")
    public Result<?> notifications(@AuthenticationPrincipal LoginUser loginUser,
                                 @RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(notificationService.pageUserNotifications(loginUser.getUserId(), page, size));
    }

    // 用户反馈
    @GetMapping("/feedbacks")
    public Result<?> feedbacks(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size,
                              @RequestParam(required = false) Integer status) {
        return Result.success(feedbackService.pageFeedbacks(page, size, status));
    }

    @PutMapping("/feedback/{id}/handle")
    public Result<?> handleFeedback(@PathVariable Long id,
                                   @RequestBody Map<String, String> form,
                                   @AuthenticationPrincipal LoginUser loginUser) {
        String reply = form.get("reply");
        Feedback feedback = feedbackService.getById(id);
        if (feedback == null) {
            return Result.error("反馈不存在");
        }
        if (!feedbackService.handleFeedback(id, reply, loginUser.getUserId())) {
            return Result.error("处理失败");
        }
        Notification notification = new Notification();
        notification.setUserId(feedback.getUserId());
        notification.setType(1);
        notification.setRelatedId(id);
        notification.setTitle("反馈已回复");
        notification.setContent("您提交的反馈《" + feedback.getTitle() + "》已处理。"
                + (reply != null && !reply.isEmpty() ? " 回复：" + reply : ""));
        notificationService.addNotification(notification);
        return Result.success("处理成功");
    }

    // 工作日志
    @GetMapping("/work-logs")
    public Result<?> workLogs(@AuthenticationPrincipal LoginUser loginUser,
                            @RequestParam(defaultValue = "1") Integer page,
                            @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(workLogService.pageUserLogs(loginUser.getUserId(), page, size));
    }

    @PostMapping("/work-log")
    public Result<?> addWorkLog(@AuthenticationPrincipal LoginUser loginUser,
                               @RequestBody WorkLog workLog) {
        workLog.setUserId(loginUser.getUserId());
        workLogService.addLog(workLog);
        return Result.success("日志已添加");
    }

    // 数据导出
    @GetMapping("/export/materials")
    public Result<?> exportMaterials() {
        return Result.success(materialService.list());
    }
}
