package com.example.back.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.entity.MaterialLike;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface MaterialLikeMapper extends BaseMapper<MaterialLike> {

    @Select("SELECT COUNT(*) FROM material_like WHERE user_id = #{userId} AND material_id = #{materialId}")
    Integer countByUserAndMaterial(Long userId, Long materialId);
}
