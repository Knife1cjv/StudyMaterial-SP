package com.example.back.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.entity.StudyPlan;
import com.exam.service.StudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/study-plan")
public class StudyPlanController {

    @Autowired
    private StudyPlanService studyPlanService;

    @GetMapping("/list")
    public Result<?> list(@AuthenticationPrincipal LoginUser loginUser,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size,
                         @RequestParam(required = false) Integer status) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        IPage<StudyPlan> result = studyPlanService.pageUserPlans(loginUser.getUserId(), page, size, status);
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<?> add(@AuthenticationPrincipal LoginUser loginUser,
                        @RequestBody StudyPlan plan) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        plan.setUserId(loginUser.getUserId());
        plan.setStatus(0);
        plan.setProgress(0);
        boolean success = studyPlanService.save(plan);
        if (success) {
            return Result.success("创建成功");
        }
        return Result.error("创建失败");
    }

    @PutMapping("/{id}")
    public Result<?> update(@PathVariable Long id,
                           @RequestBody StudyPlan plan,
                           @AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        plan.setId(id);
        boolean success = studyPlanService.updateOwnPlan(loginUser.getUserId(), plan);
        if (success) {
            return Result.success("更新成功");
        }
        return Result.error("更新失败或无权操作");
    }

    @PutMapping("/{id}/progress")
    public Result<?> updateProgress(@PathVariable Long id,
                                   @RequestParam Integer progress,
                                   @AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        boolean success = studyPlanService.updateOwnProgress(loginUser.getUserId(), id, progress);
        if (success) {
            return Result.success("进度已更新");
        }
        return Result.error("更新失败或无权操作");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id,
                           @AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        if (studyPlanService.deleteOwnPlan(loginUser.getUserId(), id)) {
            return Result.success("删除成功");
        }
        return Result.error("删除失败或无权操作");
    }
}
