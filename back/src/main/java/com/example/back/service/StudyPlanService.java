package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.StudyPlan;

public interface StudyPlanService extends IService<StudyPlan> {

    IPage<StudyPlan> pageUserPlans(Long userId, Integer page, Integer size, Integer status);

    boolean updateOwnPlan(Long userId, StudyPlan plan);

    boolean deleteOwnPlan(Long userId, Long id);

    boolean updateOwnProgress(Long userId, Long id, Integer progress);
}
