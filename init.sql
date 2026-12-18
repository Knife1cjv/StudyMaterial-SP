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
  `real_name` VARCHAR(50) DEFAULT NULL COMMENT '真实姓名',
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
('admin', 'e10adc3949ba59abbe56e057f20f883e', '系统管理员', 'admin@kaoyan.com', '13800000001', '/uploads/images/avatars/avatar_01.jpg', 2, 1, 1, '北京大学', '计算机科学', 2026, '北京大学', '计算机科学与技术', '平台管理员，负责系统运维和管理。', 0, 0, 0, '2026-01-01 08:00:00'),
('auditor_zhang', 'e10adc3949ba59abbe56e057f20f883e', '张审核', 'zhang@kaoyan.com', '13800000002', '/uploads/images/avatars/avatar_02.jpg', 1, 1, 2, '清华大学', '教育学', NULL, NULL, NULL, '资深学习资料审核员，严格把关资料质量。', 0, 0, 0, '2026-01-02 08:00:00'),
('auditor_li', 'e10adc3949ba59abbe56e057f20f883e', '李审核', 'li@kaoyan.com', '13800000003', '/uploads/images/avatars/avatar_03.jpg', 1, 1, 1, '复旦大学', '中文系', NULL, NULL, NULL, '审核员，专注资料内容的准确性和实用性评估。', 0, 0, 0, '2026-01-02 09:00:00'),
('student_wang', 'e10adc3949ba59abbe56e057f20f883e', '王小明', 'wang@kaoyan.com', '13800000004', '/uploads/images/avatars/avatar_04.jpg', 0, 1, 1, '浙江大学', '软件工程', 2026, '北京大学', '软件工程', '2026学年，系统复习软件工程专业课程。', 500, 3, 5, '2026-01-03 10:00:00'),
('student_liu', 'e10adc3949ba59abbe56e057f20f883e', '刘小红', 'liu@kaoyan.com', '13800000005', '/uploads/images/avatars/avatar_05.jpg', 0, 1, 2, '武汉大学', '法学', 2026, '中国人民大学', '法学', '法学专业，希望升入理想院校。', 300, 2, 8, '2026-01-04 10:00:00'),
('student_chen', 'e10adc3949ba59abbe56e057f20f883e', '陈小华', 'chen@kaoyan.com', '13800000006', '/uploads/images/avatars/avatar_06.jpg', 0, 1, 1, '南京大学', '数学', 2026, '中国科学院', '应用数学', '数学专业学习中，刷题是王道。', 200, 1, 12, '2026-01-05 10:00:00'),
('student_zhao', 'e10adc3949ba59abbe56e057f20f883e', '赵小芳', 'zhao@kaoyan.com', '13800000007', '/uploads/images/avatars/avatar_07.jpg', 0, 1, 2, '华中科技大学', '英语', 2026, '北京外国语大学', '英语语言文学', '英语专业跨考，加油！', 150, 1, 6, '2026-01-06 10:00:00'),
('student_sun', 'e10adc3949ba59abbe56e057f20f883e', '孙小强', 'sun@kaoyan.com', '13800000008', '/uploads/images/avatars/avatar_08.jpg', 0, 1, 1, '哈尔滨工业大学', '机械工程', 2027, '上海交通大学', '机械工程', '2027学年，提前规划学习。', 100, 2, 3, '2026-01-07 10:00:00'),
('student_zhou', 'e10adc3949ba59abbe56e057f20f883e', '周小文', 'zhou@kaoyan.com', '13800000009', '/uploads/images/avatars/avatar_09.jpg', 0, 1, 2, '四川大学', '经济学', 2026, '西南财经大学', '金融学', '经济学专业，主攻金融方向。', 80, 1, 4, '2026-01-08 10:00:00'),
('student_wu', 'e10adc3949ba59abbe56e057f20f883e', '吴小军', 'wu@kaoyan.com', '13800000010', '/uploads/images/avatars/avatar_10.jpg', 0, 1, 1, '中山大学', '历史学', 2026, '北京大学', '历史学', '历史学爱好者，热爱人文。', 120, 1, 7, '2026-01-09 10:00:00');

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
