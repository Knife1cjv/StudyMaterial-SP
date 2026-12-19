package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.OperationLog;
import com.exam.mapper.OperationLogMapper;
import com.exam.service.OperationLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    @Autowired
    private OperationLogMapper logMapper;

    @Override
    public IPage<OperationLog> pageLogs(Integer page, Integer size, String keyword, Long userId) {
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.and(w -> w.like(OperationLog::getOperation, keyword)
                    .or().like(OperationLog::getUsername, keyword));
        }
        if (userId != null) {
            wrapper.eq(OperationLog::getUserId, userId);
        }
        wrapper.orderByDesc(OperationLog::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public void addLog(Long userId, String username, String operation, String method, String params, String ip) {
        OperationLog log = new OperationLog();
        log.setUserId(userId);
        log.setUsername(username);
        log.setOperation(operation);
        log.setMethod(method);
        log.setParams(params);
        log.setIp(ip);
        log.setStatus(1);
        save(log);
    }

    @Override
    public List<Map<String, Object>> getDailyStats(String startDate) {
        return logMapper.countByDay(startDate);
    }
}
