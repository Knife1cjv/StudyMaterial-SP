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
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    @Autowired
    private SysUserService sysUserService;

    @Autowired
    private MaterialService materialService;

    @Autowired
    private DownloadRecordService downloadRecordService;

    @Autowired
    private CommentService commentService;

    @Autowired
    private ReportService reportService;

    @Autowired
    private FeedbackService feedbackService;

    @Autowired
    private AnnouncementService announcementService;

    @Autowired
    private SysConfigService configService;

    @Autowired
    private OperationLogService logService;

    @Autowired
    private MaterialCategoryService categoryService;

    @GetMapping("/dashboard")
    public Result<?> dashboard() {
        Map<String, Object> data = new HashMap<>();
        data.put("userStats", sysUserService.getStatistics());
        data.put("materialStats", materialService.getStatistics());
        data.put("downloadStats", downloadRecordService.getStatistics());
        data.put("commentStats", commentService.getStatistics());
        data.put("reportStats", reportService.getStatistics());
        data.put("feedbackStats", feedbackService.getStatistics());
        return Result.success(data);
    }

    // 用户管理
    @GetMapping("/users")
    public Result<?> users(@RequestParam(defaultValue = "1") Integer page,
                          @RequestParam(defaultValue = "10") Integer size,
                          @RequestParam(required = false) String keyword,
                          @RequestParam(required = false) Integer role,
                          @RequestParam(required = false) Integer status) {
        return Result.success(sysUserService.pageUsers(page, size, keyword, role, status));
    }

    @PutMapping("/user/{id}/status")
    public Result<?> toggleUserStatus(@PathVariable Long id) {
        boolean success = sysUserService.toggleStatus(id);
        if (success) {
            return Result.success("操作成功");
        }
        return Result.error("操作失败");
    }

    // 审核员管理
    @GetMapping("/auditors")
    public Result<?> auditors(@RequestParam(defaultValue = "1") Integer page,
                             @RequestParam(defaultValue = "10") Integer size,
                             @RequestParam(required = false) String keyword) {
        return Result.success(sysUserService.pageUsers(page, size, keyword, 1, null));
    }

    // 资料管理
    @GetMapping("/materials")
    public Result<?> materials(@RequestParam(defaultValue = "1") Integer page,
                              @RequestParam(defaultValue = "10") Integer size,
                              @RequestParam(required = false) String keyword,
                              @RequestParam(required = false) Long categoryId,
                              @RequestParam(required = false) Integer status) {
        return Result.success(materialService.pageMaterials(page, size, keyword, categoryId, null, status, null));
    }

    @PutMapping("/material/{id}/status")
    public Result<?> updateMaterialStatus(@PathVariable Long id,
                                         @RequestParam Integer status) {
        Material material = materialService.getById(id);
        if (material == null) {
            return Result.error("资料不存在");
        }
        material.setStatus(status);
        materialService.updateById(material);
        return Result.success("操作成功");
    }

    @DeleteMapping("/material/{id}")
    public Result<?> deleteMaterial(@PathVariable Long id) {
        if (materialService.deleteMaterialByAdmin(id)) {
            return Result.success("删除成功");
        }
        return Result.error("资料不存在或已删除");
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

    // 举报管理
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
        if (!reportService.handleReport(id, status, remark, loginUser.getUserId(), action)) {
            return Result.error("处理失败");
        }
        return Result.success("处理成功");
    }

    // 公告管理
    @GetMapping("/announcements")
    public Result<?> announcements(@RequestParam(defaultValue = "1") Integer page,
                                 @RequestParam(defaultValue = "10") Integer size,
                                 @RequestParam(required = false) Integer status) {
        return Result.success(announcementService.pageAnnouncements(page, size, status));
    }

    @PostMapping("/announcement")
    public Result<?> addAnnouncement(@RequestBody Announcement announcement,
                                    @AuthenticationPrincipal LoginUser loginUser) {
        announcement.setAuthorId(loginUser.getUserId());
        announcement.setStatus(1);
        announcement.setViewCount(0);
        announcementService.save(announcement);
        return Result.success("发布成功");
    }

    @PutMapping("/announcement/{id}")
    public Result<?> updateAnnouncement(@PathVariable Long id,
                                       @RequestBody Announcement announcement) {
        announcement.setId(id);
        announcementService.updateById(announcement);
        return Result.success("更新成功");
    }

    @DeleteMapping("/announcement/{id}")
    public Result<?> deleteAnnouncement(@PathVariable Long id) {
        announcementService.removeById(id);
        return Result.success("删除成功");
    }

    // 系统设置
    @GetMapping("/config")
    public Result<?> getConfig() {
        return Result.success(configService.listAll());
    }

    @PutMapping("/config")
    public Result<?> updateConfig(@RequestBody Map<String, String> configs) {
        configService.updateConfigs(configs);
        return Result.success("配置已更新");
    }

    // 操作日志
    @GetMapping("/logs")
    public Result<?> logs(@RequestParam(defaultValue = "1") Integer page,
                        @RequestParam(defaultValue = "10") Integer size,
                        @RequestParam(required = false) String keyword,
                        @RequestParam(required = false) Long userId) {
        return Result.success(logService.pageLogs(page, size, keyword, userId));
    }

    // 数据统计
    @GetMapping("/stats/monthly")
    public Result<?> monthlyStats() {
        Map<String, Object> data = new HashMap<>();
        data.put("materials", materialService.getMonthlyStats("2026-01-01"));
        data.put("downloads", downloadRecordService.getMonthlyStats("2026-01-01"));
        return Result.success(data);
    }
}
