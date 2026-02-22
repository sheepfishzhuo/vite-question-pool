/*
 Navicat Premium Dump SQL

 Source Server         : 260118
 Source Server Type    : MySQL
 Source Server Version : 80407 (8.4.7)
 Source Host           : localhost:3306
 Source Schema         : question_pool

 Target Server Type    : MySQL
 Target Server Version : 80407 (8.4.7)
 File Encoding         : 65001

 Date: 22/02/2026 17:55:10
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for announcement
-- ----------------------------
DROP TABLE IF EXISTS `announcement`;
CREATE TABLE `announcement`  (
  `id` bigint NOT NULL AUTO_INCREMENT,
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NOT NULL,
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci NULL,
  `type` int NULL DEFAULT 1,
  `status` int NULL DEFAULT 0,
  `is_top` int NULL DEFAULT 0,
  `created_by` bigint NULL DEFAULT NULL,
  `publish_time` datetime NULL DEFAULT NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP,
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  `deleted` int NULL DEFAULT 0,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_unicode_ci ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of announcement
-- ----------------------------
INSERT INTO `announcement` VALUES (1, '公告1', '123', 1, 1, 0, 1, '2026-02-22 17:20:42', '2026-02-22 15:43:17', '2026-02-22 17:20:41', 0);

-- ----------------------------
-- Table structure for category
-- ----------------------------
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '分类ID',
  `name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `parent_id` bigint NULL DEFAULT 0 COMMENT '父分类ID',
  `level` int NULL DEFAULT 1 COMMENT '层级',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  `icon` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '图标',
  `description` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '描述',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 8 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '题目分类表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of category
-- ----------------------------
INSERT INTO `category` VALUES (1, '行测', 0, 1, 1, NULL, '行政职业能力测验', '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `category` VALUES (2, '申论', 0, 1, 2, NULL, '申论', '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `category` VALUES (3, '言语理解', 1, 2, 1, NULL, '言语理解与表达', '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `category` VALUES (4, '数量关系', 1, 2, 2, NULL, '数量关系', '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `category` VALUES (5, '判断推理', 1, 2, 3, NULL, '判断推理', '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `category` VALUES (6, '资料分析', 1, 2, 4, NULL, '资料分析', '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `category` VALUES (7, '常识判断', 1, 2, 5, NULL, '常识判断', '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);

-- ----------------------------
-- Table structure for error_book
-- ----------------------------
DROP TABLE IF EXISTS `error_book`;
CREATE TABLE `error_book`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `error_count` int NULL DEFAULT 1 COMMENT '错误次数',
  `last_error_time` datetime NULL DEFAULT NULL COMMENT '最近错误时间',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_question`(`user_id` ASC, `question_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '错题本表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of error_book
-- ----------------------------
INSERT INTO `error_book` VALUES (4, 2, 4, 2, '2026-02-22 16:51:33', '2026-02-22 12:22:44', '2026-02-22 12:22:44');
INSERT INTO `error_book` VALUES (5, 2, 1, 1, '2026-02-22 16:37:02', '2026-02-22 16:37:02', '2026-02-22 16:37:02');

-- ----------------------------
-- Table structure for favorite
-- ----------------------------
DROP TABLE IF EXISTS `favorite`;
CREATE TABLE `favorite`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `uk_user_question`(`user_id` ASC, `question_id` ASC) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '收藏表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of favorite
-- ----------------------------
INSERT INTO `favorite` VALUES (2, 2, 4, '2026-02-22 16:06:39');

-- ----------------------------
-- Table structure for paper
-- ----------------------------
DROP TABLE IF EXISTS `paper`;
CREATE TABLE `paper`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '试卷ID',
  `title` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '试卷标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '试卷描述',
  `total_score` int NULL DEFAULT 100 COMMENT '总分',
  `duration` int NULL DEFAULT 120 COMMENT '考试时长(分钟)',
  `question_count` int NULL DEFAULT NULL COMMENT '题目数量',
  `exam_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '考试类型',
  `create_user_id` bigint NULL DEFAULT NULL COMMENT '创建人ID',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '试卷表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of paper
-- ----------------------------
INSERT INTO `paper` VALUES (3, '123', '123', 6, 120, 3, 'national', 1, '2026-02-22 11:33:56', '2026-02-22 12:20:52', 0);

-- ----------------------------
-- Table structure for paper_question
-- ----------------------------
DROP TABLE IF EXISTS `paper_question`;
CREATE TABLE `paper_question`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `paper_id` bigint NOT NULL COMMENT '试卷ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `score` int NULL DEFAULT 0 COMMENT '题目分值',
  `sort` int NULL DEFAULT 0 COMMENT '排序',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_paper`(`paper_id` ASC) USING BTREE,
  INDEX `idx_question`(`question_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 9 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '试卷题目关联表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of paper_question
-- ----------------------------
INSERT INTO `paper_question` VALUES (6, 3, 4, 1, 1);
INSERT INTO `paper_question` VALUES (7, 3, 1, 2, 2);
INSERT INTO `paper_question` VALUES (8, 3, 2, 3, 3);

-- ----------------------------
-- Table structure for question
-- ----------------------------
DROP TABLE IF EXISTS `question`;
CREATE TABLE `question`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '题目ID',
  `title` varchar(500) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '题目标题',
  `content` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '题目内容',
  `type` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '题目类型：single_choice-单选，multi_choice-多选，true_false-判断，essay-简答，fill_blank-填空',
  `options` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '选项JSON',
  `answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '答案',
  `analysis` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '解析',
  `difficulty` int NULL DEFAULT 1 COMMENT '难度：1-简单，2-中等，3-困难',
  `category_id` bigint NULL DEFAULT NULL COMMENT '分类ID',
  `exam_type` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '考试类型：national-国考，provincial-省考，public-事业单位',
  `year` int NULL DEFAULT NULL COMMENT '年份',
  `source` varchar(200) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '来源',
  `images` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '图片URL列表JSON',
  `view_count` int NULL DEFAULT 0 COMMENT '浏览次数',
  `correct_rate` int NULL DEFAULT 0 COMMENT '正确率百分比',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_category`(`category_id` ASC) USING BTREE,
  INDEX `idx_type`(`type` ASC) USING BTREE,
  INDEX `idx_difficulty`(`difficulty` ASC) USING BTREE,
  INDEX `idx_exam_type`(`exam_type` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '题目表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of question
-- ----------------------------
INSERT INTO `question` VALUES (1, '下列选项中，属于行政行为的是？', '下列选项中，属于行政行为的是？', 'single_choice', '[{\"key\":\"A\",\"value\":\"行政机关购买办公用品\"},{\"key\":\"B\",\"value\":\"行政机关制定规范性文件\"},{\"key\":\"C\",\"value\":\"行政机关与开发商签订购房合同\"},{\"key\":\"D\",\"value\":\"行政机关组织职工旅游\"}]', 'B', '行政行为是指行政主体在实施行政管理活动、行使行政职权过程中所作出的具有法律意义的行为。B选项制定规范性文件是行政立法行为，属于行政行为。', 1, 1, 'national', 2023, '2023年国考真题', NULL, 0, 0, '2026-02-22 00:06:51', '2026-02-22 16:17:49', 0);
INSERT INTO `question` VALUES (2, '公文处理的基本原则包括？', '公文处理的基本原则包括？', 'multi_choice', '[{\"key\":\"A\",\"value\":\"实事求是\"},{\"key\":\"B\",\"value\":\"精简高效\"},{\"key\":\"C\",\"value\":\"规范统一\"},{\"key\":\"D\",\"value\":\"安全保密\"}]', 'ABCD', '公文处理应当坚持实事求是、精简高效、规范统一、安全保密的原则。', 1, 1, 'national', 2023, '2023年国考真题', NULL, 0, 0, '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `question` VALUES (3, '111', '222', 'true_false', '', '对', '1111', 1, 4, 'national', 2021, '111', NULL, 0, 0, '2026-02-22 12:12:47', '2026-02-22 12:13:52', 1);
INSERT INTO `question` VALUES (4, '111', '111', 'true_false', '[]', '正确', '111', 1, 1, 'national', 2021, '1111', NULL, 0, 0, '2026-02-22 12:18:36', '2026-02-22 16:17:49', 0);

-- ----------------------------
-- Table structure for study_plan
-- ----------------------------
DROP TABLE IF EXISTS `study_plan`;
CREATE TABLE `study_plan`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `title` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '计划标题',
  `description` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '计划描述',
  `start_date` date NOT NULL COMMENT '开始日期',
  `end_date` date NOT NULL COMMENT '结束日期',
  `target_questions` int NULL DEFAULT 0 COMMENT '目标题目数',
  `completed_questions` int NULL DEFAULT 0 COMMENT '已完成题目数',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-进行中，1-已完成',
  `reminder` tinyint NULL DEFAULT 0 COMMENT '是否提醒：0-否，1-是',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user_id`(`user_id` ASC) USING BTREE,
  INDEX `idx_status`(`status` ASC) USING BTREE,
  INDEX `idx_start_date`(`start_date` ASC) USING BTREE,
  INDEX `idx_end_date`(`end_date` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 4 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学习计划表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of study_plan
-- ----------------------------
INSERT INTO `study_plan` VALUES (1, 2, '计划1', '计划1', '2026-02-01', '2026-02-28', 10, 6, 0, 0, '2026-02-22 16:33:24', '2026-02-22 17:13:52', 1);
INSERT INTO `study_plan` VALUES (2, 2, '计划2', '计划2', '2026-02-01', '2026-02-28', 10, 12, 0, 0, '2026-02-22 17:00:55', '2026-02-22 17:13:50', 1);
INSERT INTO `study_plan` VALUES (3, 2, '计划1', '计划1', '2026-02-01', '2026-02-28', 5, 3, 0, 0, '2026-02-22 17:14:20', '2026-02-22 17:14:20', 0);

-- ----------------------------
-- Table structure for study_plan_item
-- ----------------------------
DROP TABLE IF EXISTS `study_plan_item`;
CREATE TABLE `study_plan_item`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `plan_id` bigint NOT NULL COMMENT '计划ID',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `category_name` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '分类名称',
  `target_count` int NULL DEFAULT 0 COMMENT '目标题目数',
  `completed_count` int NULL DEFAULT 0 COMMENT '已完成题目数',
  `due_date` date NULL DEFAULT NULL COMMENT '截止日期',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-进行中，1-已完成',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除：0-未删除，1-已删除',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_plan_id`(`plan_id` ASC) USING BTREE,
  INDEX `idx_category_id`(`category_id` ASC) USING BTREE,
  INDEX `idx_due_date`(`due_date` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 5 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '学习计划明细表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of study_plan_item
-- ----------------------------
INSERT INTO `study_plan_item` VALUES (1, 1, 1, '行测', 10, 0, '2026-02-28', 0, '2026-02-22 16:33:24', '2026-02-22 16:39:42', 1);
INSERT INTO `study_plan_item` VALUES (2, 1, 1, '行测', 10, 6, '2026-02-28', 0, '2026-02-22 16:39:43', '2026-02-22 17:10:37', 0);
INSERT INTO `study_plan_item` VALUES (3, 2, 1, '行测', 10, 10, '2026-02-28', 0, '2026-02-22 17:00:55', '2026-02-22 17:10:39', 0);
INSERT INTO `study_plan_item` VALUES (4, 3, 1, '行测', 5, 3, '2026-02-28', 0, '2026-02-22 17:14:20', '2026-02-22 17:14:20', 0);

-- ----------------------------
-- Table structure for user
-- ----------------------------
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  `username` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '用户名',
  `password` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NOT NULL COMMENT '密码',
  `nickname` varchar(50) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '昵称',
  `email` varchar(100) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '邮箱',
  `phone` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT NULL COMMENT '头像URL',
  `role` varchar(20) CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL DEFAULT 'user' COMMENT '角色：admin-管理员，user-普通用户',
  `status` tinyint NULL DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `deleted` tinyint NULL DEFAULT 0 COMMENT '逻辑删除',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE INDEX `username`(`username` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 3 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user
-- ----------------------------
INSERT INTO `user` VALUES (1, 'admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', NULL, NULL, NULL, 'admin', 1, '2026-02-22 00:06:51', '2026-02-22 00:06:51', 0);
INSERT INTO `user` VALUES (2, 'yyz2000', 'e10adc3949ba59abbe56e057f20f883e', '养鱼捉', NULL, NULL, NULL, 'user', 1, '2026-02-22 00:54:41', '2026-02-22 01:00:15', 0);

-- ----------------------------
-- Table structure for user_answer
-- ----------------------------
DROP TABLE IF EXISTS `user_answer`;
CREATE TABLE `user_answer`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '答题记录ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `question_id` bigint NOT NULL COMMENT '题目ID',
  `user_answer` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL COMMENT '用户答案',
  `is_correct` tinyint NULL DEFAULT NULL COMMENT '是否正确：0-错误，1-正确',
  `answer_time` int NULL DEFAULT NULL COMMENT '答题时长(秒)',
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_question`(`question_id` ASC) USING BTREE
) ENGINE = InnoDB CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户答题记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_answer
-- ----------------------------

-- ----------------------------
-- Table structure for user_paper
-- ----------------------------
DROP TABLE IF EXISTS `user_paper`;
CREATE TABLE `user_paper`  (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `paper_id` bigint NOT NULL COMMENT '试卷ID',
  `score` int NULL DEFAULT 0 COMMENT '得分',
  `total_score` int NULL DEFAULT NULL COMMENT '总分',
  `start_time` datetime NULL DEFAULT NULL COMMENT '开始时间',
  `submit_time` datetime NULL DEFAULT NULL COMMENT '提交时间',
  `duration` int NULL DEFAULT NULL COMMENT '答题时长(秒)',
  `status` tinyint NULL DEFAULT 0 COMMENT '状态：0-未完成，1-已完成',
  `user_answers` text CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci NULL,
  `create_time` datetime NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE,
  INDEX `idx_user`(`user_id` ASC) USING BTREE,
  INDEX `idx_paper`(`paper_id` ASC) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 2 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_0900_ai_ci COMMENT = '用户试卷记录表' ROW_FORMAT = Dynamic;

-- ----------------------------
-- Records of user_paper
-- ----------------------------
INSERT INTO `user_paper` VALUES (1, 2, 3, 6, 6, '2026-02-22 17:15:01', '2026-02-22 17:15:09', 0, 1, '{\"1\":\"B\",\"2\":\"ABCD\",\"4\":\"正确\"}', '2026-02-22 17:15:01');

SET FOREIGN_KEY_CHECKS = 1;
