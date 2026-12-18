package com.example.back.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.MaterialLike;

public interface MaterialLikeService extends IService<MaterialLike> {

    boolean toggleLike(Long userId, Long materialId);

    boolean isLiked(Long userId, Long materialId);
}
