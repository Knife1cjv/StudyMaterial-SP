package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.Material;
import com.exam.entity.MaterialLike;
import com.exam.mapper.MaterialLikeMapper;
import com.exam.mapper.MaterialMapper;
import com.exam.service.MaterialLikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class MaterialLikeServiceImpl extends ServiceImpl<MaterialLikeMapper, MaterialLike> implements MaterialLikeService {

    @Autowired
    private MaterialLikeMapper likeMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public boolean toggleLike(Long userId, Long materialId) {
        if (isLiked(userId, materialId)) {
            LambdaQueryWrapper<MaterialLike> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(MaterialLike::getUserId, userId)
                   .eq(MaterialLike::getMaterialId, materialId);
            remove(wrapper);
            Material material = materialMapper.selectById(materialId);
            if (material != null) {
                material.setLikeCount(Math.max(0, material.getLikeCount() - 1));
                materialMapper.updateById(material);
            }
            return false;
        } else {
            MaterialLike like = new MaterialLike();
            like.setUserId(userId);
            like.setMaterialId(materialId);
            save(like);
            Material material = materialMapper.selectById(materialId);
            if (material != null) {
                material.setLikeCount(material.getLikeCount() + 1);
                materialMapper.updateById(material);
            }
            return true;
        }
    }

    @Override
    public boolean isLiked(Long userId, Long materialId) {
        return likeMapper.countByUserAndMaterial(userId, materialId) > 0;
    }
}
