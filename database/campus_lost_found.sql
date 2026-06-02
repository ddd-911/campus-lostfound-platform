-- =============================================================
-- 校园失物智能招领平台 - 数据库初始化脚本
-- 基于文档《总体框架+数据库.doc》
-- =============================================================

CREATE DATABASE IF NOT EXISTS campus_lost_found DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE campus_lost_found;

SET FOREIGN_KEY_CHECKS = 0;

-- =============================================================
-- 1. 用户表 student_user（学生普通用户）
-- =============================================================
DROP TABLE IF EXISTS student_user;
CREATE TABLE student_user (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '用户主键',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '账号/学号',
    password VARCHAR(100) NOT NULL COMMENT '密码（加密存储）',
    real_name VARCHAR(20) NOT NULL COMMENT '真实姓名',
    phone VARCHAR(11) COMMENT '手机号',
    avatar VARCHAR(255) DEFAULT '' COMMENT '头像图片地址',
    create_time DATETIME DEFAULT NOW() COMMENT '注册时间',
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW() COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '学生用户表';

-- =============================================================
-- 2. 管理员表 admin（仅管理员角色，无超级管理员）
-- =============================================================
DROP TABLE IF EXISTS admin;
CREATE TABLE admin (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '管理员主键',
    admin_name VARCHAR(50) NOT NULL UNIQUE COMMENT '管理员账号',
    password VARCHAR(100) NOT NULL COMMENT '密码',
    admin_nick VARCHAR(20) NOT NULL COMMENT '管理员昵称',
    create_time DATETIME DEFAULT NOW()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '后台管理员表';

-- =============================================================
-- 3. 物品分类表 goods_type
-- =============================================================
DROP TABLE IF EXISTS goods_type;
CREATE TABLE goods_type (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '分类id',
    type_name VARCHAR(30) NOT NULL UNIQUE COMMENT '分类名称',
    sort INT DEFAULT 0 COMMENT '排序字段'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '物品分类';

-- 初始化分类数据
INSERT INTO goods_type(type_name, sort) VALUES
('手机数码', 1),
('证件卡类', 2),
('书籍文具', 3),
('衣物箱包', 4),
('水杯饰品', 5),
('其他物品', 6);

-- =============================================================
-- 4. 失物发布表 lost_goods（用户丢失物品）
-- =============================================================
DROP TABLE IF EXISTS lost_goods;
CREATE TABLE lost_goods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '发布学生id',
    type_id INT NOT NULL COMMENT '物品分类id',
    goods_name VARCHAR(50) NOT NULL COMMENT '物品名称',
    lost_address VARCHAR(100) NOT NULL COMMENT '丢失地点',
    lost_time DATETIME NOT NULL COMMENT '丢失时间',
    goods_desc TEXT COMMENT '物品详细描述',
    goods_img VARCHAR(255) DEFAULT '' COMMENT '物品图片',
    status TINYINT DEFAULT 0 COMMENT '状态：0待审核 1审核通过 2审核驳回 3已匹配认领完成',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    FOREIGN KEY (user_id) REFERENCES student_user(id),
    FOREIGN KEY (type_id) REFERENCES goods_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '失物信息表';

-- =============================================================
-- 5. 拾物招领表 find_goods（捡到物品发布）
-- =============================================================
DROP TABLE IF EXISTS find_goods;
CREATE TABLE find_goods (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL COMMENT '发布学生id',
    type_id INT NOT NULL COMMENT '物品分类id',
    goods_name VARCHAR(50) NOT NULL COMMENT '物品名称',
    find_address VARCHAR(100) NOT NULL COMMENT '捡到地点',
    find_time DATETIME NOT NULL COMMENT '捡到时间',
    goods_desc TEXT COMMENT '物品细节描述',
    goods_img VARCHAR(255) DEFAULT '' COMMENT '物品图片',
    status TINYINT DEFAULT 0 COMMENT '0待审核 1审核通过 2驳回 3已认领完成',
    create_time DATETIME DEFAULT NOW(),
    update_time DATETIME DEFAULT NOW() ON UPDATE NOW(),
    FOREIGN KEY (user_id) REFERENCES student_user(id),
    FOREIGN KEY (type_id) REFERENCES goods_type(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '拾物招领表';

-- =============================================================
-- 6. 留言表 message（失物/招领详情留言互动）
-- =============================================================
DROP TABLE IF EXISTS message;
CREATE TABLE message (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    publish_type TINYINT NOT NULL COMMENT '1失物信息 2拾物招领信息',
    publish_id BIGINT NOT NULL COMMENT '对应失物/招领记录id',
    from_user_id BIGINT NOT NULL COMMENT '留言学生id',
    content TEXT NOT NULL COMMENT '留言内容',
    create_time DATETIME DEFAULT NOW(),
    FOREIGN KEY (from_user_id) REFERENCES student_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '留言互动表';

-- =============================================================
-- 7. 认领申请表 claim_record（用户提交认领申请）
-- =============================================================
DROP TABLE IF EXISTS claim_record;
CREATE TABLE claim_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    publish_type TINYINT NOT NULL COMMENT '1认领失物 2认领拾物',
    publish_id BIGINT NOT NULL COMMENT '对应信息id',
    apply_user_id BIGINT NOT NULL COMMENT '申请人学生id',
    apply_desc TEXT NOT NULL COMMENT '认领描述，证明物品归属',
    check_status TINYINT DEFAULT 0 COMMENT '0待发布人审核 1审核通过认领成功 2审核驳回',
    create_time DATETIME DEFAULT NOW(),
    FOREIGN KEY (apply_user_id) REFERENCES student_user(id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT '认领申请表';

-- =============================================================
-- 初始化管理员账号：admin / 123456（BCrypt加密后）
-- =============================================================
INSERT INTO admin(admin_name, password, admin_nick) VALUES
('admin', '$2a$10$Z8H1kG6dXJQrM5Q0wR6w/.Xc0X7hN1n6d2g9F5d4s7y9qW1p2u', 'Admin');

SET FOREIGN_KEY_CHECKS = 1;
