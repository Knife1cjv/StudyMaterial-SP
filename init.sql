-- ============================================
-- 学习资料分享平台 - 数据库初始化脚本
-- 默认管理员：用户名 admin，密码 123456（role=2，可登录后在「系统管理 → 资料管理」删除任意资料）
-- 头像/封面/资料文件均使用相对路径（如 /uploads/images/...），
-- 对应物理目录：back/uploads/（需与后端 upload.base-path 一致）
-- 初始图片为 .jpg，与 front/src/assets/images 及 back/uploads/images 中素材一致
-- ============================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS exam_share DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE exam_share;

-- ============================================
-- 1. 用户表
-- ============================================
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` VARCHAR(50) NOT NULL COMMENT '用户名',
  `password` VARCHAR(100) NOT NULL COMMENT '密码',
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '昵称/展示名',
  `email` VARCHAR(100) DEFAULT NULL COMMENT '邮箱',
  `phone` VARCHAR(20) DEFAULT NULL COMMENT '手机号',
  `avatar` VARCHAR(500) DEFAULT NULL COMMENT '头像',
  `role` TINYINT NOT NULL DEFAULT 0 COMMENT '角色：0-普通用户 1-审核员 2-管理员',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `gender` TINYINT DEFAULT 0 COMMENT '性别：0-未知 1-男 2-女',
  `school` VARCHAR(100) DEFAULT NULL COMMENT '院校',
  `major` VARCHAR(100) DEFAULT NULL COMMENT '专业',
  `target_year` INT DEFAULT NULL COMMENT '目标学年',
  `target_school` VARCHAR(100) DEFAULT NULL COMMENT '目标院校',
  `target_major` VARCHAR(100) DEFAULT NULL COMMENT '目标专业',
  `bio` VARCHAR(500) DEFAULT NULL COMMENT '个人简介',
  `points` INT DEFAULT 0 COMMENT '积分',
  `upload_count` INT DEFAULT 0 COMMENT '上传数量',
  `download_count` INT DEFAULT 0 COMMENT '下载数量',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除：0-未删除 1-已删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`),
  KEY `idx_role` (`role`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ============================================
-- 2. 资料分类表
-- ============================================
DROP TABLE IF EXISTS `material_category`;
CREATE TABLE `material_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` VARCHAR(50) NOT NULL COMMENT '分类名称',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父分类ID',
  `icon` VARCHAR(100) DEFAULT NULL COMMENT '图标',
  `sort_order` INT DEFAULT 0 COMMENT '排序',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-禁用 1-正常',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_parent_id` (`parent_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料分类表';

-- ============================================
-- 3. 学习科目表
-- ============================================
DROP TABLE IF EXISTS `exam_subject`;
CREATE TABLE `exam_subject` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '科目ID',
  `name` VARCHAR(100) NOT NULL COMMENT '科目名称',
  `code` VARCHAR(20) DEFAULT NULL COMMENT '科目代码',
  `category_id` BIGINT DEFAULT NULL COMMENT '所属分类ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习科目表';

-- ============================================
-- 4. 资料表
-- ============================================
DROP TABLE IF EXISTS `material`;
CREATE TABLE `material` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '资料ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `description` TEXT COMMENT '描述',
  `content` MEDIUMTEXT COMMENT '详情内容',
  `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
  `subject_id` BIGINT DEFAULT NULL COMMENT '科目ID',
  `user_id` BIGINT NOT NULL COMMENT '上传用户ID',
  `file_url` VARCHAR(500) DEFAULT NULL COMMENT '下载地址（http(s)外链；本地路径时走系统默认下载链接）',
  `file_name` VARCHAR(200) DEFAULT NULL COMMENT '文件名',
  `file_size` BIGINT DEFAULT 0 COMMENT '文件大小(字节)',
  `file_type` VARCHAR(20) DEFAULT NULL COMMENT '文件类型',
  `cover_image` VARCHAR(500) DEFAULT NULL COMMENT '封面图',
  `price` INT DEFAULT 0 COMMENT '积分价格',
  `download_count` INT DEFAULT 0 COMMENT '下载次数',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待审核 1-已通过 2-已拒绝 3-已下架',
  `audit_remark` VARCHAR(500) DEFAULT NULL COMMENT '审核备注',
  `audit_time` DATETIME DEFAULT NULL COMMENT '审核时间',
  `auditor_id` BIGINT DEFAULT NULL COMMENT '审核员ID',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶',
  `is_hot` TINYINT DEFAULT 0 COMMENT '是否热门',
  `tags` VARCHAR(500) DEFAULT NULL COMMENT '标签',
  `target_year` INT DEFAULT NULL COMMENT '适用学年',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_subject_id` (`subject_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料表';

-- ============================================
-- 5. 下载记录表
-- ============================================
DROP TABLE IF EXISTS `download_record`;
CREATE TABLE `download_record` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `material_id` BIGINT NOT NULL COMMENT '资料ID',
  `points_cost` INT DEFAULT 0 COMMENT '消耗积分',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '下载时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_material_id` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='下载记录表';

-- ============================================
-- 6. 收藏表
-- ============================================
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '收藏ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `material_id` BIGINT NOT NULL COMMENT '资料ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_material` (`user_id`, `material_id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_material_id` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

-- ============================================
-- 7. 评论表
-- ============================================
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `material_id` BIGINT NOT NULL COMMENT '资料ID',
  `parent_id` BIGINT DEFAULT 0 COMMENT '父评论ID',
  `reply_user_id` BIGINT DEFAULT NULL COMMENT '回复用户ID',
  `content` TEXT NOT NULL COMMENT '评论内容',
  `rating` TINYINT DEFAULT NULL COMMENT '评分1-5',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-隐藏 1-显示',
  `like_count` INT DEFAULT 0 COMMENT '点赞数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_material_id` (`material_id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ============================================
-- 8. 举报表
-- ============================================
DROP TABLE IF EXISTS `report`;
CREATE TABLE `report` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '举报ID',
  `reporter_id` BIGINT NOT NULL COMMENT '举报人ID',
  `target_type` TINYINT NOT NULL COMMENT '举报类型：1-资料 2-评论 3-用户',
  `target_id` BIGINT NOT NULL COMMENT '举报目标ID',
  `reason` VARCHAR(10) NOT NULL COMMENT '举报原因',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '详细描述',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-已处理 2-已驳回',
  `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
  `handle_remark` VARCHAR(500) DEFAULT NULL COMMENT '处理备注',
  `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_reporter_id` (`reporter_id`),
  KEY `idx_target` (`target_type`, `target_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='举报表';

-- ============================================
-- 9. 消息通知表
-- ============================================
DROP TABLE IF EXISTS `notification`;
CREATE TABLE `notification` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  `user_id` BIGINT NOT NULL COMMENT '接收用户ID',
  `title` VARCHAR(100) NOT NULL COMMENT '标题',
  `content` VARCHAR(1000) DEFAULT NULL COMMENT '内容',
  `type` TINYINT NOT NULL COMMENT '类型：1-系统通知 2-审核通知 3-下载通知 4-评论通知',
  `related_id` BIGINT DEFAULT NULL COMMENT '关联ID',
  `is_read` TINYINT NOT NULL DEFAULT 0 COMMENT '是否已读：0-未读 1-已读',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_is_read` (`is_read`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='消息通知表';

-- ============================================
-- 10. 公告表
-- ============================================
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '公告ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `author_id` BIGINT NOT NULL COMMENT '作者ID',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-草稿 1-已发布 2-已下架',
  `is_top` TINYINT DEFAULT 0 COMMENT '是否置顶',
  `view_count` INT DEFAULT 0 COMMENT '浏览次数',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_status` (`status`),
  KEY `idx_is_top` (`is_top`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='公告表';

-- ============================================
-- 11. 系统设置表
-- ============================================
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '配置ID',
  `config_key` VARCHAR(100) NOT NULL COMMENT '配置键',
  `config_value` VARCHAR(500) DEFAULT NULL COMMENT '配置值',
  `config_name` VARCHAR(100) DEFAULT NULL COMMENT '配置名称',
  `remark` VARCHAR(500) DEFAULT NULL COMMENT '备注',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';

-- ============================================
-- 12. 操作日志表
-- ============================================
DROP TABLE IF EXISTS `operation_log`;
CREATE TABLE `operation_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT DEFAULT NULL COMMENT '操作人ID',
  `username` VARCHAR(50) DEFAULT NULL COMMENT '操作人',
  `operation` VARCHAR(100) NOT NULL COMMENT '操作内容',
  `method` VARCHAR(200) DEFAULT NULL COMMENT '请求方法',
  `params` TEXT DEFAULT NULL COMMENT '请求参数',
  `ip` VARCHAR(50) DEFAULT NULL COMMENT 'IP地址',
  `status` TINYINT NOT NULL DEFAULT 1 COMMENT '状态：0-失败 1-成功',
  `error_msg` VARCHAR(1000) DEFAULT NULL COMMENT '错误信息',
  `duration` BIGINT DEFAULT NULL COMMENT '耗时(ms)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

-- ============================================
-- 13. 学习计划表
-- ============================================
DROP TABLE IF EXISTS `study_plan`;
CREATE TABLE `study_plan` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '计划ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `title` VARCHAR(100) NOT NULL COMMENT '计划标题',
  `description` VARCHAR(500) DEFAULT NULL COMMENT '计划描述',
  `subject` VARCHAR(100) DEFAULT NULL COMMENT '相关科目',
  `start_date` DATE DEFAULT NULL COMMENT '开始日期',
  `end_date` DATE DEFAULT NULL COMMENT '结束日期',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-进行中 1-已完成 2-已取消',
  `progress` INT DEFAULT 0 COMMENT '进度百分比',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` TINYINT NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='学习计划表';

-- ============================================
-- 14. 用户反馈表
-- ============================================
DROP TABLE IF EXISTS `feedback`;
CREATE TABLE `feedback` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '反馈ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `title` VARCHAR(200) NOT NULL COMMENT '标题',
  `content` TEXT NOT NULL COMMENT '内容',
  `type` TINYINT DEFAULT 1 COMMENT '类型：1-建议 2-Bug 3-投诉 4-其他',
  `status` TINYINT NOT NULL DEFAULT 0 COMMENT '状态：0-待处理 1-已处理 2-已关闭',
  `reply` TEXT DEFAULT NULL COMMENT '回复内容',
  `handler_id` BIGINT DEFAULT NULL COMMENT '处理人ID',
  `handle_time` DATETIME DEFAULT NULL COMMENT '处理时间',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户反馈表';

-- ============================================
-- 15. 工作日志表 (审核员)
-- ============================================
DROP TABLE IF EXISTS `work_log`;
CREATE TABLE `work_log` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  `user_id` BIGINT NOT NULL COMMENT '审核员ID',
  `log_date` DATE NOT NULL COMMENT '日志日期',
  `content` TEXT NOT NULL COMMENT '工作内容',
  `summary` VARCHAR(500) DEFAULT NULL COMMENT '工作总结',
  `duration_hours` DECIMAL(5,1) DEFAULT NULL COMMENT '工作时长(小时)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_log_date` (`log_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='工作日志表';

-- ============================================
-- 16. 点赞表
-- ============================================
DROP TABLE IF EXISTS `material_like`;
CREATE TABLE `material_like` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` BIGINT NOT NULL COMMENT '用户ID',
  `material_id` BIGINT NOT NULL COMMENT '资料ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_material` (`user_id`, `material_id`),
  KEY `idx_material_id` (`material_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='资料点赞表';

-- ============================================
-- 17. 审核统计表
-- ============================================
DROP TABLE IF EXISTS `audit_statistics`;
CREATE TABLE `audit_statistics` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `auditor_id` BIGINT NOT NULL COMMENT '审核员ID',
  `stat_date` DATE NOT NULL COMMENT '统计日期',
  `total_count` INT DEFAULT 0 COMMENT '审核总数',
  `approved_count` INT DEFAULT 0 COMMENT '通过数',
  `rejected_count` INT DEFAULT 0 COMMENT '拒绝数',
  `avg_audit_time` INT DEFAULT 0 COMMENT '平均审核时间(秒)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_auditor_date` (`auditor_id`, `stat_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核统计表';

-- ============================================
-- 插入测试数据
-- ============================================

-- 用户数据
INSERT INTO `sys_user` (`username`, `password`, `real_name`, `email`, `phone`, `avatar`, `role`, `status`, `gender`, `school`, `major`, `target_year`, `target_school`, `target_major`, `bio`, `points`, `upload_count`, `download_count`, `create_time`) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '平台大管家', 'admin@kaoyan.com', '13800000001', '/uploads/images/avatars/avatar_01.jpg', 2, 1, 1, '北京大学', '计算机科学', 2026, '北京大学', '计算机科学与技术', '平台管理员，负责系统运维和管理。', 0, 0, 0, '2026-01-01 08:00:00'),
('auditor_zhang', 'e10adc3949ba59abbe56e057f20f883e', '审稿老大哥', 'zhang@kaoyan.com', '13800000002', '/uploads/images/avatars/avatar_02.jpg', 1, 1, 2, '清华大学', '教育学', NULL, NULL, NULL, '资深学习资料审核员，严格把关资料质量。', 0, 0, 0, '2026-01-02 08:00:00'),
('auditor_li', 'e10adc3949ba59abbe56e057f20f883e', '挑刺小李', 'li@kaoyan.com', '13800000003', '/uploads/images/avatars/avatar_03.jpg', 1, 1, 1, '复旦大学', '中文系', NULL, NULL, NULL, '审核员，专注资料内容的准确性和实用性评估。', 0, 0, 0, '2026-01-02 09:00:00'),
('student_wang', 'e10adc3949ba59abbe56e057f20f883e', '某个学习狂', 'wang@kaoyan.com', '13800000004', '/uploads/images/avatars/avatar_04.jpg', 0, 1, 1, '浙江大学', '软件工程', 2026, '北京大学', '软件工程', '2026学年，系统复习软件工程专业课程。', 500, 3, 5, '2026-01-03 10:00:00'),
('student_liu', 'e10adc3949ba59abbe56e057f20f883e', '爱分享的小刘', 'liu@kaoyan.com', '13800000005', '/uploads/images/avatars/avatar_05.jpg', 0, 1, 2, '武汉大学', '法学', 2026, '中国人民大学', '法学', '法学专业，希望升入理想院校。', 300, 2, 8, '2026-01-04 10:00:00'),
('student_chen', 'e10adc3949ba59abbe56e057f20f883e', '刷题机器阿陈', 'chen@kaoyan.com', '13800000006', '/uploads/images/avatars/avatar_06.jpg', 0, 1, 1, '南京大学', '数学', 2026, '中国科学院', '应用数学', '数学专业学习中，刷题是王道。', 200, 1, 12, '2026-01-05 10:00:00'),
('student_zhao', 'e10adc3949ba59abbe56e057f20f883e', '背词不秃头', 'zhao@kaoyan.com', '13800000007', '/uploads/images/avatars/avatar_07.jpg', 0, 1, 2, '华中科技大学', '英语', 2026, '北京外国语大学', '英语语言文学', '英语专业跨考，加油！', 150, 1, 6, '2026-01-06 10:00:00'),
('student_sun', 'e10adc3949ba59abbe56e057f20f883e', '机房常驻选手', 'sun@kaoyan.com', '13800000008', '/uploads/images/avatars/avatar_08.jpg', 0, 1, 1, '哈尔滨工业大学', '机械工程', 2027, '上海交通大学', '机械工程', '2027学年，提前规划学习。', 100, 2, 3, '2026-01-07 10:00:00'),
('student_zhou', 'e10adc3949ba59abbe56e057f20f883e', '笔记整理控', 'zhou@kaoyan.com', '13800000009', '/uploads/images/avatars/avatar_09.jpg', 0, 1, 2, '四川大学', '经济学', 2026, '西南财经大学', '金融学', '经济学专业，主攻金融方向。', 80, 1, 4, '2026-01-08 10:00:00'),
('student_wu', 'e10adc3949ba59abbe56e057f20f883e', '资料搬运工小吴', 'wu@kaoyan.com', '13800000010', '/uploads/images/avatars/avatar_10.jpg', 0, 1, 1, '中山大学', '历史学', 2026, '北京大学', '历史学', '历史学爱好者，热爱人文。', 120, 1, 7, '2026-01-09 10:00:00');

-- 资料分类数据
INSERT INTO `material_category` (`name`, `parent_id`, `icon`, `sort_order`, `status`, `create_time`) VALUES
('公共课', 0, 'el-icon-reading', 1, 1, '2026-01-01 08:00:00'),
('专业课', 0, 'el-icon-collection', 2, 1, '2026-01-01 08:00:00'),
('复试资料', 0, 'el-icon-trophy', 3, 1, '2026-01-01 08:00:00'),
('学习资讯', 0, 'el-icon-news', 4, 1, '2026-01-01 08:00:00'),
('经验分享', 0, 'el-icon-chat-dot-round', 5, 1, '2026-01-01 08:00:00'),
('英语', 1, 'el-icon-document', 1, 1, '2026-01-01 08:00:00'),
('政治', 1, 'el-icon-document', 2, 1, '2026-01-01 08:00:00'),
('数学', 1, 'el-icon-document', 3, 1, '2026-01-01 08:00:00'),
('计算机', 2, 'el-icon-monitor', 1, 1, '2026-01-01 08:00:00'),
('法学', 2, 'el-icon-suitcase', 2, 1, '2026-01-01 08:00:00'),
('经济学', 2, 'el-icon-money', 3, 1, '2026-01-01 08:00:00'),
('教育学', 2, 'el-icon-s-cooperation', 4, 1, '2026-01-01 08:00:00'),
('文学', 2, 'el-icon-notebook-2', 5, 1, '2026-01-01 08:00:00'),
('理学', 2, 'el-icon-data-analysis', 6, 1, '2026-01-01 08:00:00'),
('工学', 2, 'el-icon-cpu', 7, 1, '2026-01-01 08:00:00'),
('医学', 2, 'el-icon-first-aid-kit', 8, 1, '2026-01-01 08:00:00'),
('农学', 2, 'el-icon-s-goods', 9, 1, '2026-01-01 08:00:00');

-- 学习科目数据
INSERT INTO `exam_subject` (`name`, `code`, `category_id`, `create_time`) VALUES
('大学英语一', '201', 6, '2026-01-01 08:00:00'),
('大学英语二', '204', 6, '2026-01-01 08:00:00'),
('思想政治', '101', 7, '2026-01-01 08:00:00'),
('高等数学一', '301', 8, '2026-01-01 08:00:00'),
('高等数学二', '302', 8, '2026-01-01 08:00:00'),
('高等数学三', '303', 8, '2026-01-01 08:00:00'),
('数据结构', '408', 9, '2026-01-01 08:00:00'),
('计算机组成原理', '408', 9, '2026-01-01 08:00:00'),
('操作系统', '408', 9, '2026-01-01 08:00:00'),
('计算机网络', '408', 9, '2026-01-01 08:00:00'),
('法理学', '612', 10, '2026-01-01 08:00:00'),
('民法学', '801', 10, '2026-01-01 08:00:00'),
('西方经济学', '802', 11, '2026-01-01 08:00:00'),
('教育学基础', '311', 12, '2026-01-01 08:00:00'),
('中国古代文学', '610', 13, '2026-01-01 08:00:00'),
('高等代数', '601', 14, '2026-01-01 08:00:00'),
('数据结构与算法', '803', 15, '2026-01-01 08:00:00');

-- 资料数据
INSERT INTO `material` (`title`, `description`, `content`, `category_id`, `subject_id`, `user_id`, `file_url`, `file_name`, `file_size`, `file_type`, `cover_image`, `price`, `download_count`, `view_count`, `like_count`, `status`, `is_top`, `is_hot`, `tags`, `target_year`, `create_time`) VALUES
('2026大学英语一真题及解析', '包含2010-2025年全部英语一真题及详细解析，含答题技巧总结', '本资料包含历年大学英语一真题，每道题都有详细的解题思路和方法总结。适合正在备考的同学反复练习。重点标注了高频考点和易错点。', 6, 1, 4, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_01.jpg', 50, 128, 580, 45, 1, 1, 1, '英语,真题,解析', 2026, '2026-01-10 09:00:00'),
('思想政治核心考点思维导图', '整理了思想政治全部核心考点，以思维导图形式呈现，方便记忆', '思维导图涵盖马原、毛中特、史纲、思修、时政五大板块，每个知识点都标注了重要程度。', 7, 3, 4, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_02.jpg', 30, 95, 420, 32, 1, 0, 1, '政治,思维导图,考点', 2026, '2026-01-12 10:00:00'),
('张宇高等数学全套笔记', '高等数学一线下课程笔记整理，含公式总结和典型例题', '按照考试大纲顺序整理，每章包含知识点总结、公式汇总、典型例题和练习题。数学一、二、三通用部分有标注。', 8, 4, 5, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_03.jpg', 80, 156, 720, 58, 1, 1, 1, '数学,笔记,张宇', 2026, '2026-01-15 08:00:00'),
('408计算机学科专业基础真题集', '近15年408真题汇编，含数据结构、组成原理、操作系统、网络四科', '按照年份和科目分类整理，每道题附有标准答案和解题思路。特别适合冲刺阶段模拟练习。', 9, 7, 6, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_04.jpg', 60, 89, 350, 28, 1, 0, 0, '408,计算机,真题', 2026, '2026-01-18 11:00:00'),
('大学英语作文模板大全', '高分作文模板20套，覆盖小作文和大作文各题型', '包含书信类、通知类、图表类、图画类等各类作文模板，每个模板附有范文和词汇替换方案。', 6, 1, 5, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_05.jpg', 40, 76, 310, 22, 1, 0, 1, '英语,作文,模板', 2026, '2026-01-20 14:00:00'),
('高等数学线性代数专项突破', '线性代数难点精讲，含大量练习题和详解', '针对高等数学中线性代数部分的重点难点进行深入讲解，配有大量练习题和详细解析。', 8, 4, 6, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_06.jpg', 35, 67, 290, 19, 1, 0, 0, '数学,线性代数,专项', 2026, '2026-01-22 09:30:00'),
('法学民法案例分析题集', '精选100道民法案例分析题，附详细答案和解题思路', '案例涵盖总则、物权、债权、合同、侵权等各编，难度从基础到提高递进排列。', 10, 12, 5, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_07.jpg', 45, 42, 180, 15, 1, 0, 0, '法学,民法,案例', 2026, '2026-01-25 15:00:00'),
('西方经济学高鸿业版课后习题答案', '完整版课后习题解答，含拓展练习', '按照高鸿业《西方经济学》教材章节编排，每章课后习题都有详细解答过程。', 11, 13, 7, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_08.jpg', 30, 55, 230, 17, 1, 0, 0, '经济学,高鸿业,习题', 2026, '2026-02-01 10:00:00'),
('升学复试英语口语模板', '升学复试英语口语常见问题及回答模板', '包含自我介绍、专业问题、日常生活等各类话题的回答模板，附音频示范。', 3, 1, 8, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_09.jpg', 25, 38, 200, 12, 1, 0, 0, '复试,英语,口语', 2026, '2026-02-05 11:00:00'),
('高等数学概率论与数理统计精讲', '概率论核心知识点详解，含大量例题', '涵盖随机事件、随机变量、数字特征、大数定律、数理统计等全部考点。', 8, 4, 7, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_10.jpg', 40, 51, 210, 14, 1, 0, 0, '数学,概率论,统计', 2026, '2026-02-08 09:00:00'),
('教育学311大纲解析', '按照最新大纲编写的311教育学专业基础考试解析', '详细解析教育学原理、中外教育史、教育心理学、教育研究方法五部分的重点内容。', 12, 14, 8, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_11.jpg', 55, 33, 160, 11, 1, 0, 0, '教育学,311,大纲', 2026, '2026-02-10 14:30:00'),
('操作系统概念精讲笔记', '基于《操作系统概念》(恐龙书)整理的学习复习笔记', '按照408考试大纲重新组织知识点，重点标注考试要点和易混淆概念。', 9, 9, 6, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_12.jpg', 35, 44, 190, 13, 1, 0, 0, '操作系统,408,恐龙书', 2026, '2026-02-12 16:00:00'),
('思想政治1000题刷题笔记', '肖秀荣1000题精选错题和易混淆知识点', '整理了1000题中的高频错题，按知识点分类，并标注了常见陷阱和应对策略。', 7, 3, 9, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_13.jpg', 20, 88, 370, 25, 1, 0, 1, '政治,1000题,刷题', 2026, '2026-02-15 10:00:00'),
('中国古代文学重点梳理', '中国古代文学史重点知识点和名词解释汇编', '按时间线梳理先秦至明清各时期的文学代表人物、作品和流派。', 13, 15, 10, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_14.jpg', 30, 27, 130, 9, 1, 0, 0, '文学,古代文学,重点', 2026, '2026-02-18 13:00:00'),
('高等代数真题解析', '近10年高等代数真题详细解析', '包含各名校高等代数真题，每题附有详细解题过程和方法总结。', 14, 16, 9, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_15.jpg', 45, 35, 150, 10, 1, 0, 0, '数学,高等代数,真题', 2026, '2026-02-20 09:00:00'),
('大学英语阅读理解技巧总结', '阅读理解各种题型的解题技巧和方法论', '针对主旨题、细节题、推理题、态度题等各类题型，总结了高效的解题方法和步骤。', 6, 1, 4, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_16.jpg', 25, 72, 300, 20, 1, 0, 1, '英语,阅读,技巧', 2026, '2026-02-22 11:00:00'),
('计算机网络复习全书', '覆盖408计算机网络全部考点的复习资料', '按照OSI七层模型和TCP/IP四层模型组织内容，每章配有练习题。', 9, 10, 6, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_17.jpg', 50, 41, 175, 16, 1, 0, 0, '计算机网络,408,全书', 2026, '2026-02-25 14:00:00'),
('学习心态调整与时间管理', '学习备考期间的心态调整方法和时间管理技巧', '从心理学角度分析学习焦虑的成因和应对方法，提供实用的时间管理工具和策略。', 5, NULL, 7, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_18.jpg', 10, 105, 480, 35, 1, 1, 1, '心态,时间管理,经验', 2026, '2026-02-28 10:00:00'),
('高等数学冲刺模拟卷', '5套高质量模拟卷，难度接近真题', '按照最新考试大纲命制，覆盖所有考点，难度梯度设计合理，适合冲刺阶段使用。', 8, 4, 5, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_19.jpg', 60, 63, 260, 18, 1, 0, 1, '数学,模拟卷,冲刺', 2026, '2026-03-01 09:00:00'),
('数据结构与算法C语言版', '基于严蔚敏教材的408数据结构复习笔记', '包含线性表、栈和队列、树和图、查找和排序等全部章节的重点内容。', 15, 17, 6, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_20.jpg', 40, 58, 240, 17, 0, 0, 0, '数据结构,C语言,408', 2026, '2026-03-03 11:00:00'),
('马克思主义基本原理考点精析', '马原全部考点的深度解析和记忆口诀', '对马原中晦涩难懂的概念进行通俗化解读，配有帮助记忆的口诀和联想方法。', 7, 3, 9, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_21.jpg', 30, 48, 200, 14, 0, 0, 0, '政治,马原,考点', 2026, '2026-03-05 10:00:00'),
('法理学精讲', '法理学核心概念和理论的深入解析', '涵盖法的本体、法的运行、法的演进、法与社会等主要板块。', 10, 11, 5, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_22.jpg', 35, 29, 120, 8, 0, 0, 0, '法学,法理学,精讲', 2026, '2026-03-08 14:00:00'),
('大学英语完形填空专项训练', '完形填空历年真题和模拟题专项训练', '精选30篇完形填空练习，每篇附有详细解析和词汇积累。', 6, 1, 8, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_23.jpg', 20, 46, 190, 11, 0, 0, 0, '英语,完形填空,训练', 2026, '2026-03-10 09:30:00'),
('西南财经大学金融学真题', '2015-2025年西南财经大学金融学真题及答案', '包含初试和复试真题，每道题都有参考答案和评分标准。', 11, 13, 7, 'https://nodejs.org/zh-cn/download', '系统默认下载页', 0, 'link', '/uploads/images/covers/cover_24.jpg', 55, 22, 95, 7, 0, 0, 0, '经济学,金融学,西财', 2026, '2026-03-12 11:00:00');

-- 下载记录数据
INSERT INTO `download_record` (`user_id`, `material_id`, `points_cost`, `create_time`) VALUES
(5, 1, 50, '2026-01-12 10:00:00'),
(6, 1, 50, '2026-01-13 11:00:00'),
(7, 2, 30, '2026-01-15 09:00:00'),
(4, 3, 80, '2026-01-16 14:00:00'),
(8, 3, 80, '2026-01-17 10:00:00'),
(9, 4, 60, '2026-01-20 08:00:00'),
(10, 5, 40, '2026-01-22 15:00:00'),
(5, 6, 35, '2026-01-25 11:00:00'),
(7, 7, 45, '2026-01-28 09:00:00'),
(6, 8, 30, '2026-02-02 14:00:00'),
(8, 9, 25, '2026-02-06 10:00:00'),
(9, 10, 40, '2026-02-09 16:00:00'),
(4, 11, 55, '2026-02-11 09:00:00'),
(10, 12, 35, '2026-02-13 11:00:00'),
(5, 13, 20, '2026-02-16 15:00:00'),
(6, 14, 30, '2026-02-19 10:00:00'),
(7, 15, 45, '2026-02-21 14:00:00'),
(8, 16, 50, '2026-02-23 09:00:00'),
(9, 17, 25, '2026-02-26 11:00:00'),
(4, 18, 10, '2026-03-01 08:00:00'),
(10, 19, 60, '2026-03-02 10:00:00'),
(5, 20, 40, '2026-03-04 14:00:00'),
(6, 1, 50, '2026-03-06 09:00:00'),
(7, 3, 80, '2026-03-07 11:00:00'),
(8, 4, 60, '2026-03-09 15:00:00');

-- 收藏数据
INSERT INTO `favorite` (`user_id`, `material_id`, `create_time`) VALUES
(4, 3, '2026-01-10 10:00:00'),
(4, 1, '2026-01-11 11:00:00'),
(5, 1, '2026-01-12 09:00:00'),
(5, 4, '2026-01-14 14:00:00'),
(6, 2, '2026-01-16 10:00:00'),
(6, 5, '2026-01-18 11:00:00'),
(7, 1, '2026-01-20 09:00:00'),
(7, 6, '2026-01-22 14:00:00'),
(8, 3, '2026-01-25 10:00:00'),
(8, 7, '2026-01-28 11:00:00'),
(9, 1, '2026-02-01 09:00:00'),
(9, 8, '2026-02-03 14:00:00'),
(10, 2, '2026-02-06 10:00:00'),
(10, 9, '2026-02-08 11:00:00'),
(4, 10, '2026-02-10 09:00:00'),
(5, 11, '2026-02-12 14:00:00'),
(6, 12, '2026-02-15 10:00:00'),
(7, 13, '2026-02-17 11:00:00'),
(8, 14, '2026-02-20 09:00:00'),
(9, 15, '2026-02-22 14:00:00');

-- 评论数据
INSERT INTO `comment` (`user_id`, `material_id`, `parent_id`, `content`, `rating`, `status`, `like_count`, `create_time`) VALUES
(5, 1, 0, '真题解析非常详细，对我的备考帮助很大！', 5, 1, 12, '2026-01-13 10:00:00'),
(6, 1, 0, '资料质量很高，推荐给同学们。', 4, 1, 8, '2026-01-14 11:00:00'),
(4, 1, 1, '谢谢认可！祝学习顺利！', NULL, 1, 3, '2026-01-14 15:00:00'),
(7, 2, 0, '思维导图整理得很清晰，方便复习记忆。', 5, 1, 15, '2026-01-16 09:00:00'),
(8, 2, 0, '建议可以加上更多颜色标注重点。', 4, 1, 5, '2026-01-18 14:00:00'),
(9, 3, 0, '数学笔记太棒了，张宇老师的课终于有文字版了。', 5, 1, 20, '2026-01-20 10:00:00'),
(10, 3, 0, '希望能补充一些例题的详细步骤。', 4, 1, 7, '2026-01-22 11:00:00'),
(4, 4, 0, '408真题集很全，从2009年到2025年都有。', 5, 1, 10, '2026-01-24 09:00:00'),
(6, 5, 0, '作文模板实用性强，已经在用了。', 4, 1, 9, '2026-01-26 14:00:00'),
(7, 6, 0, '线性代数终于搞懂了！感谢分享。', 5, 1, 11, '2026-01-28 10:00:00'),
(8, 7, 0, '民法案例分析题很经典，题型覆盖全面。', 4, 1, 6, '2026-02-02 11:00:00'),
(9, 8, 0, '经济学答案很详细，比网上找的好多了。', 5, 1, 8, '2026-02-05 09:00:00'),
(10, 9, 0, '复试口语模板帮我过了复试，感谢！', 5, 1, 14, '2026-02-08 14:00:00'),
(4, 13, 0, '1000题错题整理得很到位。', 4, 1, 7, '2026-02-16 10:00:00'),
(5, 18, 0, '学习心态真的很重要，这篇文章写得好。', 5, 1, 16, '2026-03-02 11:00:00');

-- 举报数据
INSERT INTO `report` (`reporter_id`, `target_type`, `target_id`, `reason`, `description`, `status`, `handler_id`, `handle_remark`, `handle_time`, `create_time`) VALUES
(5, 1, 21, '内容不符', '资料内容与标题描述不符，实际内容较少', 1, 2, '经核实，已要求上传者补充内容', '2026-03-06 10:00:00', '2026-03-05 15:00:00'),
(7, 1, 23, '质量太差', '资料内容质量太差，排版混乱', 0, NULL, NULL, NULL, '2026-03-10 09:00:00'),
(6, 2, 5, '恶意评论', '该评论含有恶意攻击性言论', 1, 2, '已删除该评论', '2026-03-12 11:00:00', '2026-03-11 14:00:00');

-- 消息通知数据
INSERT INTO `notification` (`user_id`, `title`, `content`, `type`, `related_id`, `is_read`, `create_time`) VALUES
(4, '资料审核通过', '您上传的资料《2026大学英语一真题及解析》已通过审核，已上架到资料库。', 2, 1, 1, '2026-01-10 10:00:00'),
(4, '下载成功', '您已成功下载资料《张宇高等数学全套笔记》，消耗80积分。', 3, 3, 1, '2026-01-16 14:00:00'),
(5, '资料审核通过', '您上传的资料《思想政治核心考点思维导图》已通过审核。', 2, 2, 1, '2026-01-12 11:00:00'),
(5, '收到新评论', '用户某个学习狂评论了您的资料《思想政治核心考点思维导图》：思维导图整理得很清晰。', 4, 2, 1, '2026-01-16 09:00:00'),
(6, '资料审核通过', '您上传的资料《408计算机学科专业基础真题集》已通过审核。', 2, 4, 0, '2026-01-18 11:00:00'),
(7, '系统通知', '欢迎使用学习资料分享平台！您已获得500初始积分。', 1, NULL, 1, '2026-01-06 10:00:00'),
(8, '系统通知', '您的资料《高等数学线性代数专项突破》被举报，请注意资料质量。', 1, 6, 0, '2026-03-05 16:00:00'),
(9, '资料审核通过', '您上传的资料《思想政治1000题刷题笔记》已通过审核。', 2, 13, 0, '2026-02-15 11:00:00'),
(4, '积分奖励', '您的资料被下载100次，获得50积分奖励！', 1, 1, 0, '2026-03-08 10:00:00'),
(10, '资料审核中', '您上传的资料《中国古代文学重点梳理》正在审核中。', 2, 14, 1, '2026-02-18 14:00:00');

-- 公告数据
INSERT INTO `announcement` (`title`, `content`, `author_id`, `status`, `is_top`, `view_count`, `create_time`) VALUES
('欢迎使用学习资料分享平台！', '学习资料分享平台正式上线！本平台致力于为同学们提供高质量的学习资料和经验分享。欢迎大家上传优质资料，共同建设学习交流社区。新用户注册即可获得500初始积分。', 1, 1, 1, 1256, '2026-01-01 08:00:00'),
('2026年学习资料征集活动', '为了帮助更多同学们，我们发起资料征集活动。上传优质资料可获得积分奖励，下载量高的资料还将获得额外奖励。欢迎大家积极参与！', 1, 1, 0, 856, '2026-01-15 10:00:00'),
('平台使用指南', '1. 注册/登录后即可浏览和下载资料\n2. 上传资料需要审核通过后才能上架\n3. 下载资料需要消耗积分\n4. 优质资料可获得更多积分奖励\n5. 请遵守平台规则，文明交流', 1, 1, 0, 632, '2026-02-01 09:00:00'),
('关于资料审核的说明', '为了保证平台资料质量，所有上传的资料都需要经过审核。审核时间一般为1-3个工作日。审核标准包括：内容准确性、资料完整性、排版规范性等。请大家耐心等待。', 2, 1, 0, 445, '2026-02-15 14:00:00'),
('期末冲刺100天特别活动', '2026学年进入冲刺阶段！平台推出模拟卷、冲刺笔记、答题技巧等学习资料专区。祝大家学业进步！', 1, 1, 1, 1023, '2026-03-01 10:00:00');

-- 系统配置数据
INSERT INTO `sys_config` (`config_key`, `config_value`, `config_name`, `remark`, `create_time`) VALUES
('site_name', '学习资料分享平台', '站点名称', '平台显示名称', '2026-01-01 08:00:00'),
('site_description', '为学习者提供优质学习资料', '站点描述', '平台简介', '2026-01-01 08:00:00'),
('register_points', '500', '注册赠送积分', '新用户注册赠送的积分数量', '2026-01-01 08:00:00'),
('upload_points', '10', '上传奖励积分', '上传资料获得的积分奖励', '2026-01-01 08:00:00'),
('daily_login_points', '5', '每日登录积分', '每日登录赠送积分', '2026-01-01 08:00:00'),
('max_upload_size', '100', '最大上传大小(MB)', '单个文件最大上传大小', '2026-01-01 08:00:00'),
('audit_auto_pass', '0', '自动审核', '是否开启自动审核', '2026-01-01 08:00:00'),
('site_logo', '/uploads/images/decor/decor_01.jpg', '站点Logo', '平台Logo地址（可选）', '2026-01-01 08:00:00'),
('contact_email', 'support@study-share.com', '联系邮箱', '平台联系邮箱', '2026-01-01 08:00:00'),
('icp_number', '', 'ICP备案号', '网站ICP备案号', '2026-01-01 08:00:00'),
('default_avatar', '/uploads/images/avatars/default.jpg', '默认头像', '用户未设置头像时使用', '2026-01-01 08:00:00'),
('default_cover', '/uploads/images/covers/default.jpg', '默认封面', '资料未设置封面时使用', '2026-01-01 08:00:00'),
('default_download_url', 'https://nodejs.org/zh-cn/download', '默认下载链接', '种子资料或未配置外链时，点击下载跳转的地址', '2026-01-01 08:00:00');

-- 操作日志数据
INSERT INTO `operation_log` (`user_id`, `username`, `operation`, `method`, `params`, `ip`, `status`, `create_time`) VALUES
(1, 'admin', '用户登录', 'POST /api/auth/login', '{"username":"admin"}', '192.168.1.100', 1, '2026-01-01 08:00:00'),
(1, 'admin', '系统配置更新', 'PUT /api/admin/config', '{"site_name":"学习资料分享平台"}', '192.168.1.100', 1, '2026-01-01 08:05:00'),
(2, 'auditor_zhang', '审核员登录', 'POST /api/auth/login', '{"username":"auditor_zhang"}', '192.168.1.101', 1, '2026-01-02 08:00:00'),
(2, 'auditor_zhang', '审核资料通过', 'PUT /api/auditor/material/audit', '{"id":1,"status":1}', '192.168.1.101', 1, '2026-01-10 10:00:00'),
(4, 'student_wang', '上传资料', 'POST /api/material/upload', '{"title":"2026大学英语一真题及解析"}', '192.168.1.102', 1, '2026-01-10 09:00:00'),
(5, 'student_liu', '下载资料', 'POST /api/material/download', '{"materialId":1}', '192.168.1.103', 1, '2026-01-12 10:00:00'),
(6, 'student_chen', '注册账号', 'POST /api/auth/register', '{"username":"student_chen"}', '192.168.1.104', 1, '2026-01-05 10:00:00'),
(7, 'student_zhao', '收藏资料', 'POST /api/favorite/add', '{"materialId":1}', '192.168.1.105', 1, '2026-01-20 09:00:00'),
(8, 'student_sun', '发表评论', 'POST /api/comment/add', '{"materialId":3,"content":"数学笔记太棒了"}', '192.168.1.106', 1, '2026-01-20 10:00:00'),
(1, 'admin', '发布公告', 'POST /api/admin/announcement', '{"title":"学习倒计时100天特别活动"}', '192.168.1.100', 1, '2026-03-01 10:00:00');

-- 审核统计数据
INSERT INTO `audit_statistics` (`auditor_id`, `stat_date`, `total_count`, `approved_count`, `rejected_count`, `avg_audit_time`, `create_time`) VALUES
(2, '2026-01-10', 5, 4, 1, 120, '2026-01-10 23:59:00'),
(2, '2026-01-11', 3, 3, 0, 95, '2026-01-11 23:59:00'),
(2, '2026-01-12', 4, 3, 1, 110, '2026-01-12 23:59:00'),
(2, '2026-01-15', 6, 5, 1, 85, '2026-01-15 23:59:00'),
(2, '2026-01-18', 7, 6, 1, 90, '2026-01-18 23:59:00'),
(3, '2026-01-20', 4, 4, 0, 75, '2026-01-20 23:59:00'),
(3, '2026-01-22', 5, 4, 1, 100, '2026-01-22 23:59:00'),
(2, '2026-02-01', 8, 7, 1, 80, '2026-02-01 23:59:00'),
(2, '2026-02-05', 6, 5, 1, 90, '2026-02-05 23:59:00'),
(3, '2026-02-10', 5, 5, 0, 70, '2026-02-10 23:59:00'),
(2, '2026-02-15', 7, 6, 1, 85, '2026-02-15 23:59:00'),
(2, '2026-03-01', 9, 8, 1, 75, '2026-03-01 23:59:00'),
(3, '2026-03-05', 6, 5, 1, 80, '2026-03-05 23:59:00'),
(2, '2026-03-10', 8, 7, 1, 70, '2026-03-10 23:59:00');

-- 学习计划数据
INSERT INTO `study_plan` (`user_id`, `title`, `description`, `subject`, `start_date`, `end_date`, `status`, `progress`, `create_time`) VALUES
(4, '英语真题冲刺', '每天做一套英语真题阅读理解', '英语', '2026-01-15', '2026-03-15', 0, 65, '2026-01-15 10:00:00'),
(4, '数学公式记忆', '每天记忆20个数学公式', '数学', '2026-02-01', '2026-03-01', 1, 100, '2026-02-01 09:00:00'),
(5, '政治背诵计划', '每天背诵2章政治知识点', '政治', '2026-01-20', '2026-03-20', 0, 45, '2026-01-20 11:00:00'),
(5, '法学案例分析', '每周完成5道民法案例分析', '法学', '2026-02-01', '2026-03-30', 0, 30, '2026-02-01 14:00:00'),
(6, '408全科复习', '系统复习408四科内容', '计算机', '2026-01-10', '2026-03-15', 0, 55, '2026-01-10 10:00:00'),
(7, '英语词汇突破', '每天背诵50个英语词汇', '英语', '2026-01-05', '2026-03-05', 1, 100, '2026-01-05 09:00:00'),
(8, '数学模拟训练', '每周完成2套数学模拟卷', '数学', '2026-02-10', '2026-03-20', 0, 25, '2026-02-10 11:00:00'),
(9, '政治时政整理', '每月整理时政热点', '政治', '2026-01-01', '2026-03-31', 0, 40, '2026-01-01 08:00:00');

-- 用户反馈数据
INSERT INTO `feedback` (`user_id`, `title`, `content`, `type`, `status`, `reply`, `handler_id`, `handle_time`, `create_time`) VALUES
(4, '建议增加批量下载功能', '有时候需要下载多份资料，逐个下载太麻烦了，希望增加批量下载功能。', 1, 1, '感谢您的建议！批量下载功能正在开发中，预计下个版本上线。', 1, '2026-02-10 10:00:00', '2026-02-08 15:00:00'),
(5, '页面加载速度慢', '在访问资料列表时，页面加载速度很慢，影响使用体验。', 2, 1, '已优化数据库查询，加载速度已提升。', 1, '2026-02-15 11:00:00', '2026-02-13 09:00:00'),
(6, '资料搜索不准确', '搜索关键词时，结果不够准确，希望能优化搜索算法。', 2, 0, NULL, NULL, NULL, '2026-03-01 14:00:00'),
(7, '积分获取方式太少', '希望增加更多获取积分的方式，比如签到、分享等。', 1, 1, '签到功能已在开发中，预计近期上线。', 1, '2026-03-08 10:00:00', '2026-03-05 11:00:00'),
(8, '手机端适配问题', '在手机浏览器上浏览时，部分页面显示不正常。', 2, 0, NULL, NULL, NULL, '2026-03-12 16:00:00');

-- 工作日志数据
INSERT INTO `work_log` (`user_id`, `log_date`, `content`, `summary`, `duration_hours`, `create_time`) VALUES
(2, '2026-01-10', '审核资料5份：英语真题1份通过，数学笔记2份通过，计算机资料1份通过，1份拒绝。', '今日审核5份资料，通过4份，拒绝1份。拒绝原因是资料内容不完整。', 3.5, '2026-01-10 18:00:00'),
(2, '2026-01-11', '审核资料3份，全部通过。处理用户反馈1条。', '今日工作顺利，所有资料质量较好。', 2.0, '2026-01-11 18:00:00'),
(2, '2026-01-15', '审核资料6份，处理举报1件。', '今日有一份资料被举报，经核实后要求上传者修改。', 4.0, '2026-01-15 18:00:00'),
(3, '2026-01-20', '审核资料4份，全部通过。更新审核标准文档。', '今日审核工作量适中，顺便更新了审核标准。', 3.0, '2026-01-20 18:00:00'),
(2, '2026-02-01', '审核资料8份，处理用户反馈2条。', '月初资料上传量较大，工作较忙。', 5.0, '2026-02-01 18:00:00'),
(2, '2026-02-15', '审核资料7份，处理举报1件。', '有一份资料涉及版权问题，已下架处理。', 4.5, '2026-02-15 18:00:00'),
(3, '2026-03-01', '审核资料9份，参与平台功能讨论会议。', '今日是期末冲刺月，资料上传量明显增加。', 6.0, '2026-03-01 18:00:00'),
(2, '2026-03-10', '审核资料8份，整理本月审核数据。', '本月审核效率有提升，平均审核时间缩短。', 5.5, '2026-03-10 18:00:00');

-- 资料点赞数据
INSERT INTO `material_like` (`user_id`, `material_id`, `create_time`) VALUES
(5, 1, '2026-01-12 10:00:00'),
(6, 1, '2026-01-13 11:00:00'),
(7, 1, '2026-01-15 09:00:00'),
(8, 1, '2026-01-16 14:00:00'),
(9, 1, '2026-01-17 10:00:00'),
(4, 2, '2026-01-18 08:00:00'),
(6, 2, '2026-01-19 11:00:00'),
(7, 2, '2026-01-20 09:00:00'),
(4, 3, '2026-01-22 14:00:00'),
(5, 3, '2026-01-23 10:00:00'),
(8, 3, '2026-01-24 11:00:00'),
(9, 3, '2026-01-25 09:00:00'),
(10, 3, '2026-01-26 14:00:00'),
(4, 4, '2026-01-28 10:00:00'),
(5, 5, '2026-01-30 11:00:00'),
(6, 6, '2026-02-01 09:00:00'),
(7, 7, '2026-02-03 14:00:00'),
(8, 8, '2026-02-05 10:00:00'),
(9, 9, '2026-02-07 11:00:00'),
(10, 10, '2026-02-09 09:00:00'),
(4, 13, '2026-02-18 14:00:00'),
(5, 13, '2026-02-19 10:00:00'),
(6, 18, '2026-03-02 11:00:00'),
(7, 18, '2026-03-03 09:00:00'),
(8, 18, '2026-03-04 14:00:00'),
(9, 18, '2026-03-05 10:00:00'),
(10, 18, '2026-03-06 11:00:00');

-- --------------------------------------------
-- 已有数据库仅更新图片路径时（素材为 .jpg）可执行：
-- UPDATE material SET cover_image = REPLACE(cover_image, '.png', '.jpg');
-- UPDATE sys_user SET avatar = REPLACE(avatar, '.png', '.jpg');
-- UPDATE sys_config SET config_value = '/uploads/images/avatars/default.jpg' WHERE config_key = 'default_avatar';
-- UPDATE sys_config SET config_value = '/uploads/images/covers/default.jpg' WHERE config_key = 'default_cover';
-- 并确保 back/uploads/images 下存在与 front/src/assets/images 相同的 jpg 素材及 default.jpg
