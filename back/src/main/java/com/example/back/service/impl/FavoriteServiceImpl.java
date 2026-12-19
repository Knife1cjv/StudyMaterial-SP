package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.Favorite;
import com.exam.entity.Material;
import com.exam.mapper.FavoriteMapper;
import com.exam.mapper.MaterialMapper;
import com.exam.service.FavoriteService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class FavoriteServiceImpl extends ServiceImpl<FavoriteMapper, Favorite> implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public boolean addFavorite(Long userId, Long materialId) {
        if (isFavorited(userId, materialId)) {
            return false;
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setMaterialId(materialId);
        return save(favorite);
    }

    @Override
    public boolean removeFavorite(Long userId, Long materialId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .eq(Favorite::getMaterialId, materialId);
        return remove(wrapper);
    }

    @Override
    public boolean isFavorited(Long userId, Long materialId) {
        return favoriteMapper.countByUserAndMaterial(userId, materialId) > 0;
    }

    @Override
    public IPage<Favorite> pageUserFavorites(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId)
               .orderByDesc(Favorite::getCreateTime);
        IPage<Favorite> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(f -> {
            Material material = materialMapper.selectById(f.getMaterialId());
            f.setMaterial(material);
        });
        return result;
    }
}
