package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.Feedback;
import com.exam.entity.SysUser;
import com.exam.mapper.FeedbackMapper;
import com.exam.mapper.SysUserMapper;
import com.exam.service.FeedbackService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class FeedbackServiceImpl extends ServiceImpl<FeedbackMapper, Feedback> implements FeedbackService {

    @Autowired
    private FeedbackMapper feedbackMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Override
    public boolean addFeedback(Feedback feedback) {
        feedback.setStatus(0);
        return save(feedback);
    }

    @Override
    public boolean handleFeedback(Long id, String reply, Long handlerId) {
        Feedback feedback = getById(id);
        if (feedback == null) {
            return false;
        }
        feedback.setStatus(1);
        feedback.setReply(reply);
        feedback.setHandlerId(handlerId);
        feedback.setHandleTime(LocalDateTime.now());
        return updateById(feedback);
    }

    @Override
    public IPage<Feedback> pageFeedbacks(Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (status != null) {
            wrapper.eq(Feedback::getStatus, status);
        }
        wrapper.orderByDesc(Feedback::getCreateTime);
        IPage<Feedback> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(f -> {
            SysUser user = userMapper.selectById(f.getUserId());
            f.setUser(user);
        });
        return result;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalFeedbacks", count());
        stats.put("pendingFeedbacks", feedbackMapper.countPending());
        return stats;
    }
}
