package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.SysUser;
import com.exam.entity.WorkLog;
import com.exam.mapper.SysUserMapper;
import com.exam.mapper.WorkLogMapper;
import com.exam.service.WorkLogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class WorkLogServiceImpl extends ServiceImpl<WorkLogMapper, WorkLog> implements WorkLogService {

    @Autowired
    private WorkLogMapper workLogMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public IPage<WorkLog> pageUserLogs(Long userId, Integer page, Integer size) {
        LambdaQueryWrapper<WorkLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(WorkLog::getUserId, userId)
               .orderByDesc(WorkLog::getLogDate);
        IPage<WorkLog> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(log -> {
            SysUser user = userMapper.selectById(log.getUserId());
            log.setUser(user);
        });
        return result;
    }

    @Override
    public boolean addLog(WorkLog workLog) {
        return save(workLog);
    }
}
