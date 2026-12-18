package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.Report;

import java.util.Map;

public interface ReportService extends IService<Report> {

    boolean addReport(Report report);

    /**
     * @param action 通过时处置：0-不处置 1-删除被举报内容 2-禁用相关普通用户
     */
    boolean handleReport(Long id, Integer status, String remark, Long handlerId, Integer action);

    IPage<Report> pageReports(Integer page, Integer size, Integer status);

    Map<String, Object> getStatistics();
}
