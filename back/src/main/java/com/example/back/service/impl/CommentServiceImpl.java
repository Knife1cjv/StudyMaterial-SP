package com.example.back.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.exam.entity.Comment;
import com.exam.entity.Material;
import com.exam.entity.SysUser;
import com.exam.mapper.CommentMapper;
import com.exam.mapper.MaterialMapper;
import com.exam.mapper.SysUserMapper;
import com.exam.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CommentServiceImpl extends ServiceImpl<CommentMapper, Comment> implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private MaterialMapper materialMapper;

    @Override
    public boolean addComment(Comment comment) {
        if (comment.getMaterialId() == null) {
            return false;
        }
        Material material = materialMapper.selectById(comment.getMaterialId());
        if (material == null || material.getStatus() == null || material.getStatus() != 1) {
            return false;
        }
        if (comment.getParentId() == null) {
            comment.setParentId(0L);
        }
        comment.setStatus(1);
        comment.setLikeCount(0);
        return save(comment);
    }

    @Override
    public IPage<Comment> pageMaterialComments(Long materialId, Integer page, Integer size) {
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getMaterialId, materialId)
               .eq(Comment::getParentId, 0L)
               .eq(Comment::getStatus, 1)
               .orderByDesc(Comment::getCreateTime);
        IPage<Comment> result = page(new Page<>(page, size), wrapper);
        result.getRecords().forEach(c -> {
            SysUser user = userMapper.selectById(c.getUserId());
            c.setUser(user);
            if (c.getReplyUserId() != null) {
                c.setReplyUser(userMapper.selectById(c.getReplyUserId()));
            }
            LambdaQueryWrapper<Comment> childWrapper = new LambdaQueryWrapper<>();
            childWrapper.eq(Comment::getParentId, c.getId())
                       .eq(Comment::getStatus, 1)
                       .orderByAsc(Comment::getCreateTime);
            List<Comment> children = list(childWrapper);
            children.forEach(child -> {
                SysUser childUser = userMapper.selectById(child.getUserId());
                child.setUser(childUser);
                if (child.getReplyUserId() != null) {
                    child.setReplyUser(userMapper.selectById(child.getReplyUserId()));
                }
            });
            c.setChildren(children);
        });
        return result;
    }

    @Override
    public Map<String, Object> getStatistics() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalComments", commentMapper.countAll());
        stats.put("avgRating", commentMapper.avgRating());
        return stats;
    }
}
