package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.OperationLog;

import java.util.List;
import java.util.Map;

public interface OperationLogService extends IService<OperationLog> {

    IPage<OperationLog> pageLogs(Integer page, Integer size, String keyword, Long userId);

    void addLog(Long userId, String username, String operation, String method, String params, String ip);

    List<Map<String, Object>> getDailyStats(String startDate);
}
