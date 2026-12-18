package com.example.back.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.entity.DownloadRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface DownloadRecordMapper extends BaseMapper<DownloadRecord> {

    @Select("SELECT COUNT(*) FROM download_record")
    Integer countAll();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count FROM download_record WHERE create_time >= #{startDate} GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<Map<String, Object>> countByMonth(String startDate);

    @Select("SELECT SUM(points_cost) as total FROM download_record")
    Long totalPointsCost();
}
