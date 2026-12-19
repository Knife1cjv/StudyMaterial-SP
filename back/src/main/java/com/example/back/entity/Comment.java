package com.example.back.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.exam.entity.SysUser;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("comment")
public class Comment implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;

    private Long materialId;

    private Long parentId;

    private Long replyUserId;

    private String content;

    private Integer rating;

    private Integer status;

    private Integer likeCount;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private SysUser user;

    @TableField(exist = false)
    private SysUser replyUser;

    @TableField(exist = false)
    private List<Comment> children;
}
