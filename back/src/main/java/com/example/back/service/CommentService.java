package com.example.back.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.exam.entity.Comment;

import java.util.Map;

public interface CommentService extends IService<Comment> {

    boolean addComment(Comment comment);

    IPage<Comment> pageMaterialComments(Long materialId, Integer page, Integer size);

    Map<String, Object> getStatistics();
}
