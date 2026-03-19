-- 建议先关闭外键检查以防中间状态报错，最后再开启 (可选，但推荐用于批量初始化)
SET FOREIGN_KEY_CHECKS = 0;

-- 1. 清理旧数据 (防止主键冲突，生产环境请谨慎使用 TRUNCATE)
TRUNCATE TABLE work_order_evidence;
TRUNCATE TABLE work_order;
TRUNCATE TABLE sys_operation_log;
TRUNCATE TABLE order_material_request;
TRUNCATE TABLE order_production;
TRUNCATE TABLE order_sales;
TRUNCATE TABLE order_purchase;
TRUNCATE TABLE stock_finished_goods;
TRUNCATE TABLE stock_raw_material;
TRUNCATE TABLE biz_customer;
TRUNCATE TABLE user;
TRUNCATE TABLE sys_enterprise;
TRUNCATE TABLE prod_shoe_style;
TRUNCATE TABLE prod_raw_material;

-- 重置自增 ID (可选)
ALTER TABLE prod_raw_material AUTO_INCREMENT = 1;
ALTER TABLE prod_shoe_style AUTO_INCREMENT = 1;
ALTER TABLE sys_enterprise AUTO_INCREMENT = 1;
ALTER TABLE user AUTO_INCREMENT = 1;
ALTER TABLE biz_customer AUTO_INCREMENT = 1;
ALTER TABLE stock_raw_material AUTO_INCREMENT = 1;
ALTER TABLE stock_finished_goods AUTO_INCREMENT = 1;
ALTER TABLE order_purchase AUTO_INCREMENT = 1;
ALTER TABLE order_sales AUTO_INCREMENT = 1;
ALTER TABLE order_production AUTO_INCREMENT = 1;
ALTER TABLE order_material_request AUTO_INCREMENT = 1;
ALTER TABLE work_order AUTO_INCREMENT = 1;

SET FOREIGN_KEY_CHECKS = 1;

-- ==========================================
-- 1. 基础数据：原料
-- ==========================================
INSERT INTO prod_raw_material (material_name, category, unit, spec_standard) VALUES
                                                                                 ('头层牛皮', '皮革', '平方英尺', 'GB/T 16799-2018'),
                                                                                 ('超纤革', '人造革', '米', 'QB/T 4146-2010'),
                                                                                 ('橡胶大底', '鞋底', '双', 'HG/T 2402-2011'),
                                                                                 ('EVA中底', '鞋底', '双', 'GB/T 21396-2008'),
                                                                                 ('聚酯纤维线', '辅料', '卷', 'FZ/T 63006-2013'),
                                                                                 ('环保胶水', '化工', '千克', 'GB 19340-2014'),
                                                                                 ('金属扣件', '五金', '百粒', 'QB/T 2171-2015'),
                                                                                 ('包装纸盒', '包材', '个', 'GB/T 6543-2008');

-- ==========================================
-- 2. 基础数据：鞋款
-- ==========================================
INSERT INTO prod_shoe_style (style_name, style_code, description, base_price) VALUES
                                                                                  ('经典尖头高跟鞋', 'SH-HEEL-001', '职场通勤必备，7cm跟高，舒适不累脚', 299.00),
                                                                                  ('复古玛丽珍鞋', 'SH-MARY-002', '圆头设计，一字带扣，甜美风格', 259.00),
                                                                                  ('轻便运动跑鞋', 'SH-SPT-003', '透气网面，减震EVA底，适合日常跑步', 399.00),
                                                                                  ('时尚短靴', 'SH-BOT-004', '冬季保暖，侧拉链设计，粗跟防滑', 459.00),
                                                                                  ('休闲乐福鞋', 'SH-LOF-005', '一脚蹬设计，真皮材质，商务休闲两用', 329.00);

-- ==========================================
-- 3. 基础数据：企业
-- ==========================================
INSERT INTO sys_enterprise (enterprise_name, unified_social_credit_code, enterprise_type, address, contact_person, contact_phone, main_category, status, quality_score) VALUES
                                                                                                                                                                            ('宏达皮革加工厂', '91330100MA1234567A', 'PRODUCTION', '浙江省温州市鹿城区工业园路88号', '张厂长', '13800138001', '皮革加工', 1, 95),
                                                                                                                                                                            ('诚信化工原料厂', '91330100MA7654321B', 'PROCUREMENT', '广东省广州市白云区化工大道12号', '李经理', '13900139002', '化工胶粘剂', 1, 92),
                                                                                                                                                                            ('极速物流有限公司', '91330100MA9876543C', 'FOLLOW_UP', '上海市浦东新区物流园5号仓', '王调度', '13700137003', '仓储物流', 1, 88),
                                                                                                                                                                            ('优选鞋材供应商', '91330100MA1122334D', 'PROCUREMENT', '福建省晋江市陈埭镇鞋材城', '陈总', '13600136004', '鞋底/五金', 1, 96),
                                                                                                                                                                            ('监管中心-总部', '91110000MA0000000X', 'PROCUREMENT', '北京市朝阳区监管大厦101', '赵监管', '13500135000', '行政管理', 1, 100);

-- ==========================================
-- 4. 用户数据 (关键步骤)
-- 预计生成的 ID:
-- SUPERVISOR: 1, 2
-- PROCUREMENT: 3, 4
-- PRODUCTION: 5, 6
-- FOLLOW_UP: 7, 8
-- ==========================================
INSERT INTO user (username, account, password_hash, email, phone, role, enterprise_id, is_active) VALUES
-- 监管 (ID 1-2)
('supervisor_zhao', '赵监管', 'e10adc3949ba59abbe56e057f20f883e', 'zhao@supervision.com', '13500135000', 'SUPERVISOR', 5, 1),
('supervisor_qian', '钱督查', 'e10adc3949ba59abbe56e057f20f883e', 'qian@supervision.com', '13500135001', 'SUPERVISOR', 5, 1),
-- 采购 (ID 3-4)
('proc_li', '李采购', 'e10adc3949ba59abbe56e057f20f883e', 'li@procurement.com', '13900139002', 'PROCUREMENT', 2, 1),
('proc_chen', '陈采购', 'e10adc3949ba59abbe56e057f20f883e', 'chen@procurement.com', '13600136004', 'PROCUREMENT', 4, 1),
-- 生产 (ID 5-6)
('prod_zhang', '张生产', 'e10adc3949ba59abbe56e057f20f883e', 'zhang@production.com', '13800138001', 'PRODUCTION', 1, 1),
('prod_sun', '孙车间主任', 'e10adc3949ba59abbe56e057f20f883e', 'sun@production.com', '13800138002', 'PRODUCTION', 1, 1),
-- 跟单 (ID 7-8) -> 修正了之前的 ID 9 的问题，现在跟单是 7 和 8
('follow_wang', '王跟单', 'e10adc3949ba59abbe56e057f20f883e', 'wang@followup.com', '13700137003', 'FOLLOW_UP', 3, 1),
('follow_zhou', '周客服', 'e10adc3949ba59abbe56e057f20f883e', 'zhou@followup.com', '13700137004', 'FOLLOW_UP', 3, 1);

-- ==========================================
-- 5. 客户数据 (修正 follower_user_id 为 7 和 8)
-- ==========================================
INSERT INTO biz_customer (customer_name, contact_info, cooperation_category, preference_tags, level, follower_user_id) VALUES
                                                                                                                           ('巴黎春天百货', 'contact@paris-spring.com | 021-88889999', '女鞋/时装', '高端,真皮,定制', 'PREMIUM', 7), -- 对应 follow_wang (ID 7)
                                                                                                                           ('淘宝优选店铺', 'shop_taobao@aliyun.com', '休闲鞋/运动鞋', '性价比,爆款,快返', 'NORMAL', 8),   -- 对应 follow_zhou (ID 8)
                                                                                                                           ('京东品牌自营', 'jd_brand@jd.com', '全品类', '品质稳定,大批量', 'PREMIUM', 7),
                                                                                                                           ('线下连锁专卖店', 'chain_store@retail.com', '通勤鞋/靴子', '舒适,经典款', 'NORMAL', 8);

-- ==========================================
-- 6. 原料库存
-- ==========================================
INSERT INTO stock_raw_material (material_id, batch_no, quantity, unit_price, warning_threshold, storage_date, supplier_enterprise_id) VALUES
                                                                                                                                          (1, 'BAT-LEATHER-202601', 5000.00, 25.50, 1000.00, '2026-01-15', 1),
                                                                                                                                          (2, 'BAT-MICRO-202602', 8000.00, 12.00, 2000.00, '2026-02-10', 4),
                                                                                                                                          (3, 'BAT-RUBBER-202601', 2000.00, 18.50, 500.00, '2026-01-20', 4),
                                                                                                                                          (6, 'BAT-GLUE-202603', 500.00, 35.00, 100.00, '2026-03-01', 2);

-- ==========================================
-- 7. 成品库存
-- ==========================================
INSERT INTO stock_finished_goods (style_id, size_spec, color_spec, quantity, warning_threshold, warehouse_location, last_in_time) VALUES
                                                                                                                                      (1, '36', 'Black', 120, 20, 'WH-A-01-01', '2026-03-10'),
                                                                                                                                      (1, '37', 'Black', 150, 20, 'WH-A-01-02', '2026-03-10'),
                                                                                                                                      (1, '36', 'Red', 80, 20, 'WH-A-02-01', '2026-03-05'),
                                                                                                                                      (3, '38', 'White', 200, 30, 'WH-B-01-01', '2026-03-12'),
                                                                                                                                      (3, '39', 'Blue', 180, 30, 'WH-B-01-02', '2026-03-12'),
                                                                                                                                      (4, '37', 'Brown', 90, 15, 'WH-C-01-01', '2026-02-28');

-- ==========================================
-- 8. 采购订单 (purchaser_user_id: 3 或 4)
-- ==========================================
INSERT INTO order_purchase (purchase_order_no, purchaser_user_id, material_id, quantity, unit_price, total_amount, supplier_remark, expected_arrival_date, status) VALUES
                                                                                                                                                                       ('PO-20260317-001', 3, 1, 2000.00, 24.00, 48000.00, '急需用于春季订单', '2026-03-25', 'MATCHED'),
                                                                                                                                                                       ('PO-20260317-002', 4, 3, 1000.00, 17.50, 17500.00, '分批送货', '2026-03-28', 'PENDING_MATCH'),
                                                                                                                                                                       ('PO-20260310-003', 3, 6, 300.00, 32.00, 9600.00, '注意低温运输', '2026-03-15', 'COMPLETED');

-- ==========================================
-- 9. 销售订单 (customer_id: 1-4, follower_user_id: 7-8, producer_user_id: 5)
-- ==========================================
INSERT INTO order_sales (order_no, customer_id, follower_user_id, style_id, size_spec, color_spec, quantity, unit_price, total_amount, delivery_requirement, expected_delivery_date, status, producer_user_id) VALUES
                                                                                                                                                                                                                   ('SO-20260315-001', 1, 7, 1, '36', 'Black', 50, 299.00, 14950.00, '需精美礼盒包装', '2026-03-25', 'IN_PROD', 5),
                                                                                                                                                                                                                   ('SO-20260316-002', 2, 8, 3, '38', 'White', 100, 399.00, 39900.00, '普通纸箱即可', '2026-03-30', 'PENDING_PROD', NULL),
                                                                                                                                                                                                                   ('SO-20260310-003', 3, 7, 4, '37', 'Brown', 30, 459.00, 13770.00, '加急发货', '2026-03-20', 'DELIVERED', 5);

-- ==========================================
-- 10. 生产订单 (sales_order_id: 1-3, producer_user_id: 5)
-- ==========================================
INSERT INTO order_production (prod_order_no, sales_order_id, producer_user_id, style_id, quantity, plan_start_date, plan_end_date, actual_start_date, status) VALUES
                                                                                                                                                                  ('PROD-20260316-001', 1, 5, 1, 50, '2026-03-17', '2026-03-24', '2026-03-17', 'IN_PROGRESS'),
                                                                                                                                                                  ('PROD-20260316-002', 2, 5, 3, 100, '2026-03-20', '2026-03-29', NULL, 'PENDING');

-- ==========================================
-- 11. 原料需求 (prod_order_id: 1-2, requester_user_id: 5)
-- ==========================================
INSERT INTO order_material_request (request_no, prod_order_id, requester_user_id, material_id, required_quantity, required_date, status, matched_purchase_order_id) VALUES
                                                                                                                                                                        ('REQ-20260317-001', 1, 5, 1, 200.00, '2026-03-18', 'MATCHED', 1),
                                                                                                                                                                        ('REQ-20260317-002', 1, 5, 6, 20.00, '2026-03-18', 'ARRIVED', 3),
                                                                                                                                                                        ('REQ-20260317-003', 2, 5, 3, 100.00, '2026-03-20', 'PENDING_MATCH', NULL);

-- ==========================================
-- 12. 操作日志
-- ==========================================
INSERT INTO sys_operation_log (business_type, business_id, operator_user_id, action_type, old_status, new_status, remark) VALUES
                                                                                                                              ('SALES_ORDER', 1, 7, 'CREATE', NULL, 'PENDING_PROD', '创建销售订单'),
                                                                                                                              ('SALES_ORDER', 1, 5, 'UPDATE_STATUS', 'PENDING_PROD', 'IN_PROD', '开始排产'),
                                                                                                                              ('PURCHASE_ORDER', 1, 3, 'UPDATE_STATUS', 'PENDING_MATCH', 'MATCHED', '已匹配供应商'),
                                                                                                                              ('PROD_ORDER', 1, 5, 'START_PROD', 'PENDING', 'IN_PROGRESS', '产线已启动');

-- ==========================================
-- 13. 监管工单 (issuer: 1, target_ent: 1, target_user: 5)
-- ==========================================
INSERT INTO work_order (wo_no, title, type, issuer_user_id, target_enterprise_id, target_user_id, related_business_id, content_detail, deadline, status) VALUES
                                                                                                                                                             ('WO-20260317-001', '关于春季订单生产进度的检查', 'PROD_CHECK', 1, 1, 5, 1, '请汇报SO-20260315-001订单的当前生产进度及质检情况，需在3日内完成。', '2026-03-20 18:00:00', 'PROCESSING'),
                                                                                                                                                             ('WO-20260316-002', '原材料库存预警核查', 'PROCUREMENT_CHECK', 2, 2, 3, NULL, '系统显示环保胶水库存低于阈值，请核实采购计划并及时补货。', '2026-03-18 12:00:00', 'PENDING_RECEIVE');

-- ==========================================
-- 14. 工单凭证
-- ==========================================
INSERT INTO work_order_evidence (work_order_id, submitter_user_id, evidence_content, file_urls) VALUES
    (1, 5, '当前生产进度50%，首件检验合格。', '["http://oss.example.com/evidence/prog_001.jpg", "http://oss.example.com/evidence/qc_report.pdf"]');