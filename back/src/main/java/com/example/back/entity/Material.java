package com.example.back.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.exam.entity.ExamSubject;
import com.exam.entity.MaterialCategory;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@TableName("material")
@JsonIgnoreProperties({"handler"})
public class Material implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String title;

    private String description;

    private String content;

    private Long categoryId;

    private Long subjectId;

    private Long userId;

    private String fileUrl;

    private String fileName;

    private Long fileSize;

    private String fileType;

    private String coverImage;

    private Integer price;

    private Integer downloadCount;

    private Integer viewCount;

    private Integer likeCount;

    private Integer status;

    private String auditRemark;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime auditTime;

    private Long auditorId;

    private Integer isTop;

    private Integer isHot;

    private String tags;

    private Integer targetYear;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private SysUser user;

    @TableField(exist = false)
    private MaterialCategory category;

    @TableField(exist = false)
    private ExamSubject subject;

    @TableField(exist = false)
    private Boolean isFavorited;

    @TableField(exist = false)
    private Boolean isLiked;
}
