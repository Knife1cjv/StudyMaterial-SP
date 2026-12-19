package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.WorkLog;

import java.util.List;

public interface WorkLogService extends IService<WorkLog> {

    IPage<WorkLog> pageUserLogs(Long userId, Integer page, Integer size);

    boolean addLog(WorkLog workLog);
}
