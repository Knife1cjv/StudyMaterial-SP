package com.example.back.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.ExamSubject;

import java.util.List;

public interface ExamSubjectService extends IService<ExamSubject> {

    List<ExamSubject> listByCategoryId(Long categoryId);
}
