package com.example.back.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.entity.Comment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface CommentMapper extends BaseMapper<Comment> {

    @Select("SELECT COUNT(*) FROM comment WHERE deleted = 0 AND status = 1")
    Integer countAll();

    @Select("SELECT AVG(rating) as avg_rating FROM comment WHERE deleted = 0 AND status = 1 AND rating IS NOT NULL")
    Double avgRating();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count FROM comment WHERE deleted = 0 AND create_time >= #{startDate} GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    java.util.List<Map<String, Object>> countByMonth(String startDate);
}
