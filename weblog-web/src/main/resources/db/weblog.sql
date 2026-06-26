-- ============================================================
-- Weblog 数据库初始化脚本
-- 适用 MySQL 8.0+
-- ============================================================

CREATE DATABASE IF NOT EXISTS `weblog` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE `weblog`;

-- ------------------------------------------------------------
-- 1. 用户表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_user`;
CREATE TABLE `t_user` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(64) NOT NULL COMMENT '用户名',
  `password` VARCHAR(255) NOT NULL COMMENT '密码(BCrypt加密)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除(0:否 1:是)',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ------------------------------------------------------------
-- 2. 用户角色表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_user_role`;
CREATE TABLE `t_user_role` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` VARCHAR(64) NOT NULL COMMENT '用户名',
  `role` VARCHAR(64) NOT NULL COMMENT '角色',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色表';

-- ------------------------------------------------------------
-- 3. 分类表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_category`;
CREATE TABLE `t_category` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(64) NOT NULL COMMENT '分类名称',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类表';

-- ------------------------------------------------------------
-- 4. 标签表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_tag`;
CREATE TABLE `t_tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `name` VARCHAR(64) NOT NULL COMMENT '标签名称',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签表';

-- ------------------------------------------------------------
-- 5. 文章表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_article`;
CREATE TABLE `t_article` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` VARCHAR(255) NOT NULL COMMENT '文章标题',
  `cover` VARCHAR(512) DEFAULT NULL COMMENT '文章封面',
  `summary` VARCHAR(512) DEFAULT NULL COMMENT '文章摘要',
  `content` LONGTEXT COMMENT '文章内容(Markdown/HTML)',
  `category_id` BIGINT DEFAULT NULL COMMENT '分类ID',
  `read_num` INT NOT NULL DEFAULT 0 COMMENT '阅读数',
  `is_top` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否置顶',
  `status` TINYINT(1) NOT NULL DEFAULT 1 COMMENT '状态(0:草稿 1:已发布)',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  KEY `idx_category` (`category_id`),
  KEY `idx_status` (`status`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- ------------------------------------------------------------
-- 6. 文章标签关联表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_article_tag`;
CREATE TABLE `t_article_tag` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `article_id` BIGINT NOT NULL COMMENT '文章ID',
  `tag_id` BIGINT NOT NULL COMMENT '标签ID',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `is_deleted` TINYINT(1) NOT NULL DEFAULT 0 COMMENT '是否删除',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_article_tag` (`article_id`, `tag_id`),
  KEY `idx_article` (`article_id`),
  KEY `idx_tag` (`tag_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关联表';

-- ------------------------------------------------------------
-- 7. 博客设置表
-- ------------------------------------------------------------
DROP TABLE IF EXISTS `t_blog_setting`;
CREATE TABLE `t_blog_setting` (
  `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `blog_name` VARCHAR(128) DEFAULT NULL COMMENT '博客名称',
  `author` VARCHAR(64) DEFAULT NULL COMMENT '作者',
  `introduction` VARCHAR(512) DEFAULT NULL COMMENT '个人介绍',
  `avatar` VARCHAR(512) DEFAULT NULL COMMENT '头像URL',
  `github` VARCHAR(255) DEFAULT NULL COMMENT 'GitHub地址',
  `gitee` VARCHAR(255) DEFAULT NULL COMMENT 'Gitee地址',
  `email` VARCHAR(128) DEFAULT NULL COMMENT '邮箱',
  `csdn` VARCHAR(255) DEFAULT NULL COMMENT 'CSDN地址',
  `zhihu` VARCHAR(255) DEFAULT NULL COMMENT '知乎地址',
  `juejin` VARCHAR(255) DEFAULT NULL COMMENT '掘金地址',
  `copyright` VARCHAR(255) DEFAULT NULL COMMENT '版权信息',
  `create_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='博客设置表';

-- ============================================================
-- 初始数据
-- ============================================================

-- 默认管理员账号 (admin / 123456, BCrypt加密)
INSERT INTO `t_user` (`username`, `password`) VALUES
('admin', '$2a$10$7JB720yubVSZvUI0rEqK/.VqGOZTH.ulu33dHOiBE8ByOhJIrdAu2');

-- 管理员角色
INSERT INTO `t_user_role` (`username`, `role`) VALUES
('admin', 'ROLE_ADMIN');

-- 分类示例数据
INSERT INTO `t_category` (`name`) VALUES
('后端开发'),
('前端开发'),
('数据库'),
('运维部署'),
('生活随笔');

-- 标签示例数据
INSERT INTO `t_tag` (`name`) VALUES
('Java'),
('Spring Boot'),
('Vue'),
('MySQL'),
('Redis'),
('Linux');

-- 博客设置
INSERT INTO `t_blog_setting` (`blog_name`, `author`, `introduction`, `copyright`) VALUES
('张涵硕的博客', '张涵硕', 'Stay hungry, stay foolish.', 'Copyright © 2026 张涵硕');

-- 示例文章
INSERT INTO `t_article` (`title`, `cover`, `summary`, `content`, `category_id`, `read_num`, `status`) VALUES
('Spring Boot 入门教程', 'https://picsum.photos/seed/spring/600/300', 'Spring Boot 是由 Pivotal 团队提供的全新框架，其设计目的是用来简化新 Spring 应用的初始搭建以及开发过程。', '# Spring Boot 入门\n\nSpring Boot 是一个非常流行的 Java 开发框架。\n\n## 特性\n- 简化配置\n- 内嵌 Tomcat\n- 独立运行\n\n## 快速开始\n```java\n@SpringBootApplication\npublic class App {\n    public static void main(String[] args) {\n        SpringApplication.run(App.class, args);\n    }\n}\n```', 1, 100, 1),
('Vue 3 组合式 API 详解', 'https://picsum.photos/seed/vue/600/300', 'Vue 3 引入了组合式 API（Composition API），它是一组基于函数的 API，让我们可以更灵活地组织组件逻辑。', '# Vue 3 组合式 API\n\nVue 3 是 Vue.js 的最新版本。\n\n## 核心特性\n- Composition API\n- Teleport\n- Fragments\n- Suspense', 2, 80, 1),
('MySQL 索引优化实战', 'https://picsum.photos/seed/mysql/600/300', '索引是 MySQL 中提高查询性能的重要手段，本文将介绍索引的原理和优化方法。', '# MySQL 索引优化\n\n## 索引类型\n- B+Tree 索引\n- 哈希索引\n- 全文索引', 3, 60, 1);

-- 文章标签关联
INSERT INTO `t_article_tag` (`article_id`, `tag_id`) VALUES
(1, 1), (1, 2),
(2, 3),
(3, 4);
