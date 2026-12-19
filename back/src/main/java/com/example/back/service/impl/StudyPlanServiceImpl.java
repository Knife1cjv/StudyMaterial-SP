package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.StudyPlan;
import com.exam.mapper.StudyPlanMapper;
import com.exam.service.StudyPlanService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StudyPlanServiceImpl extends ServiceImpl<StudyPlanMapper, StudyPlan> implements StudyPlanService {

    @Autowired
    private StudyPlanMapper planMapper;

    @Override
    public IPage<StudyPlan> pageUserPlans(Long userId, Integer page, Integer size, Integer status) {
        LambdaQueryWrapper<StudyPlan> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(StudyPlan::getUserId, userId);
        if (status != null) {
            wrapper.eq(StudyPlan::getStatus, status);
        }
        wrapper.orderByDesc(StudyPlan::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    public boolean updateOwnPlan(Long userId, StudyPlan plan) {
        StudyPlan existing = getById(plan.getId());
        if (existing == null || !existing.getUserId().equals(userId)) {
            return false;
        }
        existing.setTitle(plan.getTitle());
        existing.setDescription(plan.getDescription());
        existing.setSubject(plan.getSubject());
        existing.setStartDate(plan.getStartDate());
        existing.setEndDate(plan.getEndDate());
        if (plan.getProgress() != null) {
            existing.setProgress(plan.getProgress());
            if (plan.getProgress() >= 100) {
                existing.setStatus(1);
            }
        }
        return updateById(existing);
    }

    @Override
    public boolean deleteOwnPlan(Long userId, Long id) {
        StudyPlan existing = getById(id);
        if (existing == null || !existing.getUserId().equals(userId)) {
            return false;
        }
        return removeById(id);
    }

    @Override
    public boolean updateOwnProgress(Long userId, Long id, Integer progress) {
        StudyPlan plan = getById(id);
        if (plan == null || !plan.getUserId().equals(userId)) {
            return false;
        }
        plan.setProgress(progress);
        if (progress >= 100) {
            plan.setStatus(1);
        }
        return updateById(plan);
    }
}
