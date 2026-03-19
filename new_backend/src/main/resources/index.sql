-- 创建数据库
CREATE DATABASE IF NOT EXISTS shoe_factory_platform DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE shoe_factory_platform;

-- ==========================================
-- 1. 基础信息与用户体系 (整合您的 User 表)
-- ==========================================

-- 1.1 企业信息表 (新增：用于管理入驻厂商，关联用户)
CREATE TABLE sys_enterprise (
                                enterprise_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                enterprise_name VARCHAR(100) NOT NULL COMMENT '企业名称',
                                unified_social_credit_code VARCHAR(50) UNIQUE COMMENT '统一社会信用代码',
                                enterprise_type ENUM('PROCUREMENT', 'PRODUCTION', 'FOLLOW_UP') NOT NULL COMMENT '企业类型：采购/生产/跟单',
                                address VARCHAR(255) COMMENT '地址',
                                contact_person VARCHAR(50) COMMENT '联系人',
                                contact_phone VARCHAR(20) COMMENT '联系电话',
                                main_category VARCHAR(100) COMMENT '主营品类',
                                status TINYINT DEFAULT 1 COMMENT '状态：1正常，2异常(限制操作)，3待审核',
                                quality_score INT DEFAULT 100 COMMENT '合作质量评分',
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='企业信息表';
ALTER TABLE sys_enterprise
    MODIFY COLUMN enterprise_type VARCHAR(100) COMMENT '企业类型';
-- 1.2 用户表 (基于您提供的表结构进行增强)
-- 注意：这里重新定义了表结构以包含 enterprise_id 和外键，如果您已创建表，请执行下方的 ALTER 语句
DROP TABLE IF EXISTS `user`;

CREATE TABLE `user` (
                        `id` BIGINT NOT NULL AUTO_INCREMENT COMMENT '用户唯一标识',
                        `username` VARCHAR(255) NOT NULL UNIQUE COMMENT '用户名（唯一，用于登录）',
                        `account` VARCHAR(255) COMMENT '用户昵称/真实姓名',
                        `password_hash` VARCHAR(255) NOT NULL COMMENT '加密后的密码',
                        `email` VARCHAR(255) COMMENT '邮箱地址',
                        `address` VARCHAR(500) COMMENT '个人地址',
                        `avatar` VARCHAR(500) COMMENT '头像URL',
                        `phone` VARCHAR(20) COMMENT '手机号 (新增，便于联系)',

    -- 核心业务字段
                        `role` VARCHAR(50) NOT NULL DEFAULT 'FOLLOW_UP' COMMENT '角色：SUPERVISOR(监管), PROCUREMENT(采购), PRODUCTION(生产), FOLLOW_UP(跟单)',
                        `enterprise_id` BIGINT DEFAULT NULL COMMENT '所属企业ID (监管端可为NULL)',

                        `is_active` TINYINT DEFAULT 1 COMMENT '是否激活：1是，0否',
                        `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
                        `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,

                        PRIMARY KEY (`id`),
                        UNIQUE KEY `uk_username` (`username`),
                        KEY `idx_role` (`role`),
                        KEY `idx_enterprise` (`enterprise_id`),

    -- 外键约束：关联到企业表
                        CONSTRAINT `fk_user_enterprise` FOREIGN KEY (`enterprise_id`) REFERENCES `sys_enterprise` (`enterprise_id`) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='统一用户表 (整合版)';

-- 【如果您已经创建了 user 表且不想删表重建，请执行以下 ALTER 语句代替上面的 CREATE TABLE】
/*
ALTER TABLE `user`
    ADD COLUMN `phone` VARCHAR(20) COMMENT '手机号' AFTER `avatar`,
    ADD COLUMN `enterprise_id` BIGINT DEFAULT NULL COMMENT '所属企业ID' AFTER `role`,
    ADD COLUMN `is_active` TINYINT DEFAULT 1 COMMENT '是否激活' AFTER `enterprise_id`,
    ADD COLUMN `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP AFTER `is_active`,
    ADD COLUMN `updated_at` DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP AFTER `created_at`,
    ADD CONSTRAINT `fk_user_enterprise` FOREIGN KEY (`enterprise_id`) REFERENCES `sys_enterprise` (`enterprise_id`) ON DELETE SET NULL;
*/

-- 1.3 客户表 (跟单端管理的下游客户)
CREATE TABLE biz_customer (
                              customer_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                              customer_name VARCHAR(100) NOT NULL,
                              contact_info VARCHAR(255) COMMENT '联系方式',
                              cooperation_category VARCHAR(100) COMMENT '合作品类',
                              preference_tags VARCHAR(255) COMMENT '需求偏好标签',
                              level ENUM('PREMIUM', 'NORMAL') DEFAULT 'NORMAL' COMMENT '客户分级：优质/普通',
                              follower_user_id BIGINT COMMENT '负责跟进的跟单员ID',
                              created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                              CONSTRAINT `fk_customer_follower` FOREIGN KEY (`follower_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB COMMENT='客户信息表';

-- ==========================================
-- 2. 商品与库存体系
-- ==========================================

-- 2.1 女鞋款式/SKU定义
CREATE TABLE prod_shoe_style (
                                 style_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                 style_name VARCHAR(100) NOT NULL COMMENT '款式名称',
                                 style_code VARCHAR(50) UNIQUE COMMENT '款式编码',
                                 description TEXT COMMENT '款式描述',
                                 base_price DECIMAL(10, 2) COMMENT '基准报价',
                                 created_at DATETIME DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB COMMENT='女鞋款式表';

-- 2.2 成品库存 (跟单端管理)
CREATE TABLE stock_finished_goods (
                                      stock_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                      style_id BIGINT NOT NULL,
                                      size_spec VARCHAR(20) NOT NULL COMMENT '尺码规格',
                                      color_spec VARCHAR(20) NOT NULL COMMENT '颜色规格',
                                      quantity INT NOT NULL DEFAULT 0 COMMENT '当前库存数量',
                                      warning_threshold INT DEFAULT 10 COMMENT '预警阈值',
                                      warehouse_location VARCHAR(100) COMMENT '库位',
                                      last_in_time DATETIME COMMENT '最近入库时间',
                                      updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                      CONSTRAINT `fk_stock_style` FOREIGN KEY (`style_id`) REFERENCES `prod_shoe_style` (`style_id`),
                                      UNIQUE KEY `uk_style_spec` (`style_id`, `size_spec`, `color_spec`)
) ENGINE=InnoDB COMMENT='成品女鞋库存表';

-- 2.3 原料定义
CREATE TABLE prod_raw_material (
                                   material_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   material_name VARCHAR(100) NOT NULL COMMENT '原料名称',
                                   category VARCHAR(50) COMMENT '原料品类',
                                   unit VARCHAR(20) COMMENT '计量单位',
                                   spec_standard VARCHAR(100) COMMENT '规格标准'
) ENGINE=InnoDB COMMENT='原料基础信息表';

-- 2.4 原料库存 (采购端管理)
CREATE TABLE stock_raw_material (
                                    stock_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                    material_id BIGINT NOT NULL,
                                    batch_no VARCHAR(50) COMMENT '批次号',
                                    quantity DECIMAL(10, 2) NOT NULL DEFAULT 0,
                                    unit_price DECIMAL(10, 2) COMMENT '入库单价',
                                    warning_threshold DECIMAL(10, 2) DEFAULT 0,
                                    storage_date DATE,
                                    supplier_enterprise_id BIGINT COMMENT '供应商企业ID',
                                    updated_at DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                    CONSTRAINT `fk_raw_mat_def` FOREIGN KEY (`material_id`) REFERENCES `prod_raw_material` (`material_id`),
                                    CONSTRAINT `fk_raw_mat_sup` FOREIGN KEY (`supplier_enterprise_id`) REFERENCES `sys_enterprise` (`enterprise_id`)
) ENGINE=InnoDB COMMENT='原料库存表';

-- ==========================================
-- 3. 核心业务流程 (订单链)
-- ==========================================

-- 3.1 销售订单 (跟单端发起)
CREATE TABLE order_sales (
                             sales_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                             order_no VARCHAR(50) UNIQUE NOT NULL COMMENT '销售订单号',
                             customer_id BIGINT NOT NULL,
                             follower_user_id BIGINT NOT NULL COMMENT '跟单员ID (关联 user 表)',
                             style_id BIGINT NOT NULL,
                             size_spec VARCHAR(20),
                             color_spec VARCHAR(20),
                             quantity INT NOT NULL,
                             unit_price DECIMAL(10, 2) NOT NULL,
                             total_amount DECIMAL(12, 2),
                             delivery_requirement TEXT COMMENT '交付要求',
                             expected_delivery_date DATE,
                             status ENUM('PENDING_PROD', 'IN_PROD', 'DELIVERED', 'COMPLETED', 'CANCELLED') DEFAULT 'PENDING_PROD',
                             producer_user_id BIGINT COMMENT '绑定的生产端对接人 (关联 user 表)',
                             created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                             completed_at DATETIME,
                             CONSTRAINT `fk_sales_cust` FOREIGN KEY (`customer_id`) REFERENCES `biz_customer` (`customer_id`),
                             CONSTRAINT `fk_sales_follower` FOREIGN KEY (`follower_user_id`) REFERENCES `user` (`id`),
                             CONSTRAINT `fk_sales_style` FOREIGN KEY (`style_id`) REFERENCES `prod_shoe_style` (`style_id`),
                             CONSTRAINT `fk_sales_producer` FOREIGN KEY (`producer_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB COMMENT='女鞋销售订单表';

-- 3.2 生产订单 (生产端执行)
CREATE TABLE order_production (
                                  prod_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                  prod_order_no VARCHAR(50) UNIQUE NOT NULL,
                                  sales_order_id BIGINT COMMENT '关联的销售订单ID',
                                  producer_user_id BIGINT NOT NULL COMMENT '生产负责人 (关联 user 表)',
                                  style_id BIGINT NOT NULL,
                                  quantity INT NOT NULL,
                                  plan_start_date DATE,
                                  plan_end_date DATE,
                                  actual_start_date DATE,
                                  actual_end_date DATE,
                                  status ENUM('PENDING', 'IN_PROGRESS', 'FINISHED', 'DELIVERED') DEFAULT 'PENDING',
                                  delivery_logistics_no VARCHAR(100) COMMENT '物流单号',
                                  delivery_method VARCHAR(50) COMMENT '物流方式',
                                  is_signed TINYINT DEFAULT 0 COMMENT '是否签收',
                                  created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                  CONSTRAINT `fk_prod_sales` FOREIGN KEY (`sales_order_id`) REFERENCES `order_sales` (`sales_order_id`),
                                  CONSTRAINT `fk_prod_user` FOREIGN KEY (`producer_user_id`) REFERENCES `user` (`id`),
                                  CONSTRAINT `fk_prod_style` FOREIGN KEY (`style_id`) REFERENCES `prod_shoe_style` (`style_id`)
) ENGINE=InnoDB COMMENT='生产订单表';
ALTER TABLE order_production
    MODIFY COLUMN status ENUM(
        'PENDING',
        'SCHEDULED',
        'PROCESSING',
        'COMPLETED',
        'HALTED',
        'REJECTED',      -- 如果有这个状态也加上
        'CANCELLED'      -- <--- 必须添加这一项
        ) DEFAULT 'PENDING';
-- 3.3 原料需求单 (生产端提报 -> 采购端对接)
CREATE TABLE order_material_request (
                                        request_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                        request_no VARCHAR(50) UNIQUE NOT NULL,
                                        prod_order_id BIGINT COMMENT '关联的生产订单',
                                        requester_user_id BIGINT NOT NULL COMMENT '提报人 (关联 user 表)',
                                        material_id BIGINT NOT NULL,
                                        required_quantity DECIMAL(10, 2) NOT NULL,
                                        required_date DATE NOT NULL,
                                        status ENUM('PENDING_MATCH', 'MATCHED', 'ARRIVED', 'CANCELLED') DEFAULT 'PENDING_MATCH',
                                        matched_purchase_order_id BIGINT COMMENT '关联的采购订单ID',
                                        remark VARCHAR(255),
                                        created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                        CONSTRAINT `fk_req_prod` FOREIGN KEY (`prod_order_id`) REFERENCES `order_production` (`prod_order_id`),
                                        CONSTRAINT `fk_req_user` FOREIGN KEY (`requester_user_id`) REFERENCES `user` (`id`),
                                        CONSTRAINT `fk_req_mat` FOREIGN KEY (`material_id`) REFERENCES `prod_raw_material` (`material_id`)
) ENGINE=InnoDB COMMENT='原料需求提报表';

-- 3.4 采购订单 (采购端发布)
CREATE TABLE order_purchase (
                                purchase_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                purchase_order_no VARCHAR(50) UNIQUE NOT NULL,
                                purchaser_user_id BIGINT NOT NULL COMMENT '采购员 (关联 user 表)',
                                material_id BIGINT NOT NULL,
                                quantity DECIMAL(10, 2) NOT NULL,
                                unit_price DECIMAL(10, 2),
                                total_amount DECIMAL(12, 2),
                                supplier_remark TEXT,
                                delivery_requirement TEXT,
                                expected_arrival_date DATE,
                                status ENUM('PENDING_MATCH', 'MATCHED', 'COMPLETED') DEFAULT 'PENDING_MATCH',
                                created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                                completed_at DATETIME,
                                CONSTRAINT `fk_purch_user` FOREIGN KEY (`purchaser_user_id`) REFERENCES `user` (`id`),
                                CONSTRAINT `fk_purch_mat` FOREIGN KEY (`material_id`) REFERENCES `prod_raw_material` (`material_id`)
) ENGINE=InnoDB COMMENT='原料采购订单表';

-- ==========================================
-- 4. 监管工单体系
-- ==========================================

-- 4.1 监管工单主表
CREATE TABLE work_order (
                            work_order_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                            wo_no VARCHAR(50) UNIQUE NOT NULL,
                            title VARCHAR(200) NOT NULL,
                            type ENUM('SALES_CHECK', 'PROD_CHECK', 'PROCUREMENT_CHECK', 'DATA_REPORT', 'RECTIFICATION') NOT NULL,
                            issuer_user_id BIGINT NOT NULL COMMENT '监管发起人 (关联 user 表)',
                            target_enterprise_id BIGINT COMMENT '目标企业ID',
                            target_user_id BIGINT COMMENT '目标具体负责人 (关联 user 表)',
                            related_business_id BIGINT COMMENT '关联的业务订单ID',
                            content_detail TEXT NOT NULL,
                            deadline DATETIME NOT NULL,
                            status ENUM('PENDING_RECEIVE', 'PROCESSING', 'PENDING_AUDIT', 'COMPLETED', 'REJECTED') DEFAULT 'PENDING_RECEIVE',
                            reject_reason TEXT,
                            audit_user_id BIGINT,
                            audit_time DATETIME,
                            created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
                            CONSTRAINT `fk_wo_issuer` FOREIGN KEY (`issuer_user_id`) REFERENCES `user` (`id`),
                            CONSTRAINT `fk_wo_ent` FOREIGN KEY (`target_enterprise_id`) REFERENCES `sys_enterprise` (`enterprise_id`),
                            CONSTRAINT `fk_wo_target` FOREIGN KEY (`target_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB COMMENT='监管工单表';
ALTER TABLE work_order MODIFY COLUMN type VARCHAR(50);
ALTER TABLE work_order
    MODIFY COLUMN status ENUM(
        'PENDING_RECEIVE',
        'PROCESSING',
        'PENDING_AUDIT',
        'COMPLETED',
        'REJECTED',
        'CANCELLED'
        ) DEFAULT 'PENDING_RECEIVE';
-- 4.2 工单凭证与反馈
CREATE TABLE work_order_evidence (
                                     evidence_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     work_order_id BIGINT NOT NULL,
                                     submitter_user_id BIGINT NOT NULL COMMENT '提交人 (关联 user 表)',
                                     evidence_content TEXT,
                                     file_urls JSON COMMENT '图片/文件凭证URL列表',
                                     submit_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                     CONSTRAINT `fk_ev_wo` FOREIGN KEY (`work_order_id`) REFERENCES `work_order` (`work_order_id`),
                                     CONSTRAINT `fk_ev_user` FOREIGN KEY (`submitter_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB COMMENT='工单完成凭证表';

-- ==========================================
-- 5. 全流程日志与追踪
-- ==========================================

-- 5.1 订单/工单操作日志
CREATE TABLE sys_operation_log (
                                   log_id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                   business_type ENUM('SALES_ORDER', 'PROD_ORDER', 'PURCHASE_ORDER', 'WORK_ORDER') NOT NULL,
                                   business_id BIGINT NOT NULL,
                                   operator_user_id BIGINT COMMENT '操作人 (关联 user 表)',
                                   action_type VARCHAR(50) NOT NULL,
                                   old_status VARCHAR(50),
                                   new_status VARCHAR(50),
                                   remark TEXT,
                                   operation_time DATETIME DEFAULT CURRENT_TIMESTAMP,
                                   INDEX `idx_business` (`business_type`, `business_id`),
                                   CONSTRAINT `fk_log_user` FOREIGN KEY (`operator_user_id`) REFERENCES `user` (`id`)
) ENGINE=InnoDB COMMENT='全流程操作日志表';

-- ==========================================
-- 6. 数据初始化示例 (可选)
-- ==========================================
-- 插入一个监管端用户示例
-- INSERT INTO `user` (`username`, `account`, `password_hash`, `role`, `is_active`)
-- VALUES ('admin_supervisor', '监管管理员', 'e10adc3949ba59abbe56e057f20f883e', 'SUPERVISOR', 1);

-- 插入一个企业示例
-- INSERT INTO `sys_enterprise` (`enterprise_name`, `enterprise_type`, `status`)
-- VALUES ('某某鞋材加工厂', 'PRODUCTION', 1);

-- 更新用户关联企业
-- UPDATE `user` SET `enterprise_id` = 1 WHERE `username` = 'factory_user_01';