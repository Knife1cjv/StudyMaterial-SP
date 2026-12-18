package com.example.back.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.entity.Material;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface MaterialMapper extends BaseMapper<Material> {

    @Select("SELECT COUNT(*) FROM material WHERE deleted = 0 AND status = 1")
    Integer countApproved();

    @Select("SELECT COUNT(*) FROM material WHERE deleted = 0 AND status = 0")
    Integer countPending();

    @Select("SELECT status, COUNT(*) as count FROM material WHERE deleted = 0 GROUP BY status")
    List<Map<String, Object>> countByStatus();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count FROM material WHERE deleted = 0 AND create_time >= #{startDate} GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<Map<String, Object>> countByMonth(String startDate);

    @Select("SELECT category_id, COUNT(*) as count FROM material WHERE deleted = 0 AND status = 1 GROUP BY category_id ORDER BY count DESC LIMIT 10")
    List<Map<String, Object>> countByCategory();

    @Select("SELECT SUM(download_count) as total FROM material WHERE deleted = 0")
    Long totalDownloads();

    @Select("SELECT SUM(view_count) as total FROM material WHERE deleted = 0")
    Long totalViews();

    @Select("SELECT DISTINCT target_year FROM material WHERE deleted = 0 AND target_year IS NOT NULL ORDER BY target_year DESC")
    List<Integer> listTargetYears();

    @Select("SELECT DISTINCT target_year FROM sys_user WHERE deleted = 0 AND target_year IS NOT NULL ORDER BY target_year DESC")
    List<Integer> listUserTargetYears();
}
