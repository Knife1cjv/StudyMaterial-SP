package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.Feedback;

import java.util.Map;

public interface FeedbackService extends IService<Feedback> {

    boolean addFeedback(Feedback feedback);

    boolean handleFeedback(Long id, String reply, Long handlerId);

    IPage<Feedback> pageFeedbacks(Integer page, Integer size, Integer status);

    Map<String, Object> getStatistics();
}
