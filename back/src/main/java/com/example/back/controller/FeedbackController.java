package com.example.back.controller;

import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.entity.Feedback;
import com.exam.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/feedback")
public class FeedbackController {

    @Autowired
    private FeedbackService feedbackService;

    @PostMapping("/add")
    public Result<?> add(@AuthenticationPrincipal LoginUser loginUser,
                        @RequestBody Feedback feedback) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        if (feedback.getTitle() == null || feedback.getTitle().trim().isEmpty()
                || feedback.getContent() == null || feedback.getContent().trim().isEmpty()) {
            return Result.error("请填写标题和内容");
        }
        feedback.setUserId(loginUser.getUserId());
        boolean success = feedbackService.addFeedback(feedback);
        if (success) {
            return Result.success("反馈提交成功");
        }
        return Result.error("提交失败");
    }
}
