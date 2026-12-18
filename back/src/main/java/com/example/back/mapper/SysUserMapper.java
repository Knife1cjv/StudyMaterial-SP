package com.example.back.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.exam.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND role = 0")
    Integer countStudents();

    @Select("SELECT COUNT(*) FROM sys_user WHERE deleted = 0 AND role = 1")
    Integer countAuditors();

    @Select("SELECT role, COUNT(*) as count FROM sys_user WHERE deleted = 0 GROUP BY role")
    List<Map<String, Object>> countByRole();

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as count FROM sys_user WHERE deleted = 0 AND create_time >= #{startDate} GROUP BY DATE_FORMAT(create_time, '%Y-%m') ORDER BY month")
    List<Map<String, Object>> countByMonth(String startDate);
}
