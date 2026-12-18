package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.Favorite;

public interface FavoriteService extends IService<Favorite> {

    boolean addFavorite(Long userId, Long materialId);

    boolean removeFavorite(Long userId, Long materialId);

    boolean isFavorited(Long userId, Long materialId);

    IPage<Favorite> pageUserFavorites(Long userId, Integer page, Integer size);
}
