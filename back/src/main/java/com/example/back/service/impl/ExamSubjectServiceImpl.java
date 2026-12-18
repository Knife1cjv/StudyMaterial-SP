package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.ExamSubject;
import com.exam.mapper.ExamSubjectMapper;
import com.exam.service.ExamSubjectService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ExamSubjectServiceImpl extends ServiceImpl<ExamSubjectMapper, ExamSubject> implements ExamSubjectService {

    @Autowired
    private ExamSubjectMapper subjectMapper;

    @Override
    public List<ExamSubject> listByCategoryId(Long categoryId) {
        LambdaQueryWrapper<ExamSubject> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExamSubject::getCategoryId, categoryId);
        return list(wrapper);
    }
}
