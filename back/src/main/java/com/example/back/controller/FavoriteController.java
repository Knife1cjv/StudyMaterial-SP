package com.example.back.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.exam.common.LoginUser;
import com.exam.common.Result;
import com.exam.entity.Favorite;
import com.exam.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/favorite")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @GetMapping("/list")
    public Result<?> list(@AuthenticationPrincipal LoginUser loginUser,
                         @RequestParam(defaultValue = "1") Integer page,
                         @RequestParam(defaultValue = "10") Integer size) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        IPage<Favorite> result = favoriteService.pageUserFavorites(loginUser.getUserId(), page, size);
        return Result.success(result);
    }

    @PostMapping("/add")
    public Result<?> add(@AuthenticationPrincipal LoginUser loginUser,
                        @RequestParam Long materialId) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        boolean success = favoriteService.addFavorite(loginUser.getUserId(), materialId);
        if (success) {
            return Result.success("收藏成功");
        }
        return Result.error("已收藏");
    }

    @DeleteMapping("/{materialId}")
    public Result<?> remove(@AuthenticationPrincipal LoginUser loginUser,
                           @PathVariable Long materialId) {
        if (loginUser == null) {
            return Result.error("请先登录");
        }
        favoriteService.removeFavorite(loginUser.getUserId(), materialId);
        return Result.success("取消收藏成功");
    }
}
