package com.example.back.controller;

import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.entity.Comment;
import com.exam.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @PostMapping("/add")
    public Result<?> add(@AuthenticationPrincipal LoginUser loginUser,
                        @RequestBody Comment comment) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        comment.setUserId(loginUser.getUserId());
        boolean success = commentService.addComment(comment);
        if (success) {
            return Result.success("评论成功");
        }
        return Result.error("评论失败");
    }

    @DeleteMapping("/{id}")
    public Result<?> delete(@PathVariable Long id,
                           @AuthenticationPrincipal LoginUser loginUser) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        Comment comment = commentService.getById(id);
        if (comment == null) {
            return Result.error("评论不存在");
        }
        if (!comment.getUserId().equals(loginUser.getUserId()) && loginUser.getRole() < 1) {
            return Result.error("无权删除");
        }
        commentService.removeById(id);
        return Result.success("删除成功");
    }
}
