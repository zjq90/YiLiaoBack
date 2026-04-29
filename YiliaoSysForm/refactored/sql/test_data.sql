-- 测试数据脚本

USE yiliao_sys;

-- ============================================
-- 1. 文章管理模块测试数据
-- ============================================

-- 文章分类
INSERT INTO article_category (name, parent_id, sort, status) VALUES
('医疗资讯', 0, 1, 1),
('健康科普', 0, 2, 1),
('行业动态', 0, 3, 1),
('医疗政策', 0, 4, 1),
('养生保健', 0, 5, 1);

-- 文章
INSERT INTO article (category_id, title, summary, content, cover_image, author, view_count, is_top, is_hot, status, publish_time) VALUES
(1, '医疗人工智能发展报告2026', '本文分析了医疗人工智能的最新发展趋势和应用案例...', '医疗人工智能正在快速发展...', '/uploads/article/1.jpg', '张三', 1256, 1, 1, 1, '2026-04-01 10:00:00'),
(2, '春季养生小常识', '春季是养生的好时机，以下是一些养生小常识...', '春季养生要注意...', '/uploads/article/2.jpg', '李四', 892, 0, 1, 1, '2026-04-05 09:30:00'),
(3, '最新医保政策解读', '2026年医保政策有哪些变化？本文为您详细解读...', '医保政策调整内容...', '/uploads/article/3.jpg', '王五', 2341, 1, 0, 1, '2026-04-10 14:00:00'),
(5, '中医养生保健知识大全', '中医养生强调天人合一，以下是一些实用的养生方法...', '中医养生理论...', '/uploads/article/4.jpg', '赵六', 567, 0, 0, 1, '2026-04-15 11:20:00');

-- 文件上传记录
INSERT INTO file_upload (file_name, file_path, file_size, file_type, file_ext, module, upload_admin_id) VALUES
('article_1.jpg', '/uploads/article/1.jpg', 245678, 'image/jpeg', 'jpg', 'article', 1),
('article_2.jpg', '/uploads/article/2.jpg', 356789, 'image/jpeg', 'jpg', 'article', 1),
('health_report.pdf', '/uploads/file/health_report.pdf', 1024567, 'application/pdf', 'pdf', 'file', 1);

-- ============================================
-- 2. 交易统计模块测试数据
-- ============================================

-- 订单数据
INSERT INTO orders (order_no, customer_id, supplier_id, total_amount, discount_amount, pay_amount, freight_amount, order_type, status, pay_status, pay_time, receiver_name, receiver_phone, receiver_address) VALUES
('ORD202604200001', 1, 1, 299.00, 20.00, 279.00, 0.00, 0, 3, 1, '2026-04-20 10:30:00', '张三', '13800138001', '北京市朝阳区xxx街道'),
('ORD202604200002', 2, 1, 599.00, 50.00, 549.00, 10.00, 0, 3, 1, '2026-04-20 11:20:00', '李四', '13800138002', '上海市浦东新区xxx路'),
('ORD202604200003', 1, 2, 199.00, 0.00, 199.00, 0.00, 1, 3, 1, '2026-04-20 14:00:00', '张三', '13800138001', '北京市朝阳区xxx街道'),
('ORD202604210001', 3, 1, 899.00, 100.00, 799.00, 0.00, 0, 2, 1, '2026-04-21 09:15:00', '王五', '13800138003', '广州市天河区xxx路'),
('ORD202604210002', 1, 2, 399.00, 30.00, 369.00, 5.00, 0, 1, 1, '2026-04-21 16:30:00', '张三', '13800138001', '北京市朝阳区xxx街道'),
('ORD202604220001', 2, 1, 159.00, 0.00, 159.00, 0.00, 0, 3, 1, '2026-04-22 10:00:00', '李四', '13800138002', '上海市浦东新区xxx路');

-- 订单明细
INSERT INTO order_item (order_id, order_no, product_id, product_name, product_price, quantity, amount) VALUES
(1, 'ORD202604200001', 1, '医用口罩', 29.90, 10, 299.00),
(2, 'ORD202604200002', 2, '电子体温计', 299.00, 2, 599.00),
(3, 'ORD202604200003', 3, '血压计', 199.00, 1, 199.00),
(4, 'ORD202604210001', 4, '血糖仪', 449.50, 2, 899.00),
(5, 'ORD202604210002', 1, '医用口罩', 29.90, 5, 149.50),
(5, 'ORD202604210002', 2, '电子体温计', 299.00, 1, 299.00),
(6, 'ORD202604220001', 5, '创可贴', 15.90, 10, 159.00);

-- 支付记录
INSERT INTO payment (payment_no, order_id, order_no, customer_id, payment_method, amount, status, pay_time) VALUES
('PAY202604200001', 1, 'ORD202604200001', 1, 'wechat', 279.00, 1, '2026-04-20 10:30:00'),
('PAY202604200002', 2, 'ORD202604200002', 2, 'alipay', 549.00, 1, '2026-04-20 11:20:00'),
('PAY202604200003', 3, 'ORD202604200003', 1, 'wechat', 199.00, 1, '2026-04-20 14:00:00'),
('PAY202604210001', 4, 'ORD202604210001', 3, 'alipay', 799.00, 1, '2026-04-21 09:15:00'),
('PAY202604210002', 5, 'ORD202604210002', 1, 'balance', 369.00, 1, '2026-04-21 16:30:00'),
('PAY202604220001', 6, 'ORD202604220001', 2, 'wechat', 159.00, 1, '2026-04-22 10:00:00');

-- ============================================
-- 3. 营销活动模块测试数据
-- ============================================

-- 营销活动（已有promotion表，添加更多活动）
INSERT INTO promotion (name, type, product_id, promotion_price, start_time, end_time, stock, sold, min_bargain_price, bargain_days, status) VALUES
('口罩限时秒杀', 2, 1, 9.90, '2026-04-25 10:00:00', '2026-04-25 12:00:00', 100, 0, NULL, NULL, 1),
('体温计砍价活动', 3, 2, 199.00, '2026-04-20 00:00:00', '2026-04-30 23:59:59', 50, 5, 99.00, 7, 1),
('血压计限时折扣', 1, 3, 159.00, '2026-04-20 00:00:00', '2026-04-27 23:59:59', 200, 45, NULL, NULL, 1);

-- 砍价记录
INSERT INTO bargain_record (promotion_id, customer_id, product_id, current_price, min_price, bargain_count, end_time, status) VALUES
(2, 1, 2, 159.00, 99.00, 3, '2026-04-27 10:00:00', 0),
(2, 2, 2, 129.00, 99.00, 5, '2026-04-28 14:30:00', 0);

-- 砍价助力记录
INSERT INTO bargain_helper (bargain_record_id, helper_id, bargain_amount) VALUES
(1, 2, 20.00),
(1, 3, 15.00),
(1, 4, 5.00),
(2, 1, 25.00),
(2, 3, 20.00),
(2, 4, 15.00),
(2, 5, 10.00);

-- ============================================
-- 4. 会员管理模块测试数据
-- ============================================

-- 会员分组
INSERT INTO member_group (name, description, sort, status) VALUES
('普通会员', '默认普通会员组', 1, 1),
('VIP会员', '付费VIP会员', 2, 1),
('SVIP会员', '超级VIP会员', 3, 1),
('测试会员', '测试用户分组', 99, 1);

-- 会员标签
INSERT INTO member_tag (name, tag_color, description, sort) VALUES
('新用户', '#1890ff', '注册不满30天的用户', 1),
('活跃用户', '#52c41a', '近7天有登录或消费', 2),
('高价值用户', '#fa8c16', '消费金额超过5000元', 3),
('待激活', '#ff4d4f', '注册后未激活', 4);

-- 会员等级
INSERT INTO member_level (name, level, min_points, max_points, discount_rate, description, status) VALUES
('青铜会员', 1, 0, 999, 1.00, '入门级别', 1),
('白银会员', 2, 1000, 4999, 0.95, '中级会员，享95折', 1),
('黄金会员', 3, 5000, 9999, 0.90, '高级会员，享9折', 1),
('铂金会员', 4, 10000, 49999, 0.85, 'VIP会员，享85折', 1),
('钻石会员', 5, 50000, NULL, 0.80, '顶级会员，享8折', 1);

-- 更新客户表的会员相关信息
UPDATE customer SET group_id = 1, level_id = 1, points = 500 WHERE id = 1;
UPDATE customer SET group_id = 1, level_id = 2, points = 1500 WHERE id = 2;
UPDATE customer SET group_id = 2, level_id = 3, points = 6000 WHERE id = 3;

-- 客户-标签关联
INSERT INTO customer_tag_rel (customer_id, tag_id) VALUES
(1, 1),
(1, 2),
(2, 2),
(2, 3),
(3, 2),
(3, 3);

-- 积分记录
INSERT INTO points_record (customer_id, points, balance_points, type, business_no, remark) VALUES
(1, 100, 100, 1, 'ORD202604200001', '消费获得积分'),
(1, 50, 150, 2, NULL, '每日签到'),
(1, 200, 350, 1, 'ORD202604200003', '消费获得积分'),
(1, 150, 500, 1, 'ORD202604210002', '消费获得积分'),
(2, 200, 200, 1, 'ORD202604200002', '消费获得积分'),
(2, 500, 700, 3, NULL, '邀请好友注册奖励'),
(2, 800, 1500, 1, 'ORD202604220001', '消费获得积分'),
(3, 600, 600, 1, 'ORD202604210001', '消费获得积分');

-- 账户流水
INSERT INTO account_transaction (customer_id, transaction_no, type, amount, balance, business_no, remark) VALUES
(1, 'TXN202604200001', 2, -279.00, 721.00, 'ORD202604200001', '订单消费'),
(1, 'TXN202604200002', 2, -199.00, 522.00, 'ORD202604200003', '订单消费'),
(1, 'TXN202604210001', 2, -369.00, 153.00, 'ORD202604210002', '订单消费'),
(2, 'TXN202604200001', 5, 50.00, 1050.00, NULL, '分销佣金'),
(3, 'TXN202604210001', 6, 100.00, 2100.00, NULL, '注册奖励');

-- 提现配置
INSERT INTO withdrawal_config (min_amount, max_amount, daily_limit, fee_rate, min_fee, status) VALUES
(1.00, 10000.00, 3, 0.0000, 0.00, 1);

-- 奖励配置
INSERT INTO reward_config (reward_type, reward_points, reward_amount, description, status) VALUES
('register', 100, 0.00, '新用户注册奖励', 1),
('first_order', 200, 10.00, '首单奖励', 1),
('invite', 500, 50.00, '邀请好友注册奖励', 1);

-- 推广人记录
INSERT INTO referrer_record (customer_id, referrer_id, reward_amount, reward_points, status) VALUES
(2, 1, 50.00, 500, 1),
(3, 2, 50.00, 500, 1);

-- ============================================
-- 5. 供应商管理模块测试数据
-- ============================================

-- 供应商
INSERT INTO supplier (supplier_name, contact_name, contact_phone, contact_email, address, license_no, bank_name, bank_account, bank_account_name, settlement_rate, balance, status) VALUES
('北京医疗器械有限公司', '张经理', '13900139001', 'contact@bj-medical.com', '北京市海淀区中关村大街1号', '京食药监械经营许20200001', '中国工商银行北京分行', '6222021000123456789', '北京医疗器械有限公司', 0.9500, 25890.50, 1),
('上海健康科技有限公司', '李经理', '13900139002', 'contact@sh-health.com', '上海市浦东新区张江高科技园区', '沪食药监械经营许20200002', '中国建设银行上海分行', '6227001000123456789', '上海健康科技有限公司', 0.9300, 18560.00, 1),
('广州医疗设备有限公司', '王经理', '13900139003', 'contact@gz-medical.com', '广州市天河区珠江新城', '粤食药监械经营许20200003', '中国农业银行广州分行', '6228481000123456789', '广州医疗设备有限公司', 0.9400, 0.00, 1);

-- 供应商结算记录
INSERT INTO supplier_settlement (settlement_no, supplier_id, start_date, end_date, order_count, total_amount, platform_fee, settlement_amount, bank_name, bank_account, bank_account_name, status, audit_time, audit_admin_id) VALUES
('SET20260401001', 1, '2026-03-25', '2026-03-31', 15, 28560.00, 1428.00, 27132.00, '中国工商银行北京分行', '6222021000123456789', '北京医疗器械有限公司', 3, '2026-04-01 15:30:00', 1),
('SET20260415001', 1, '2026-04-01', '2026-04-15', 8, 15680.00, 784.00, 14896.00, '中国工商银行北京分行', '6222021000123456789', '北京医疗器械有限公司', 1, '2026-04-16 10:00:00', 1),
('SET20260420001', 2, '2026-04-01', '2026-04-20', 10, 12560.00, 879.20, 11680.80, '中国建设银行上海分行', '6227001000123456789', '上海健康科技有限公司', 0, NULL, NULL);

-- ============================================
-- 6. 分销管理模块测试数据
-- ============================================

-- 分销配置
INSERT INTO distributor_config (is_open, self_buy, max_level, level1_rate, level2_rate, level3_rate, min_withdraw, status) VALUES
(1, 1, 2, 0.1000, 0.0500, 0.0000, 10.00, 1);

-- 分销员
INSERT INTO distributor (customer_id, distributor_no, level, total_income, withdraw_income, available_income, total_team, total_orders, status, join_time) VALUES
(1, 'DS20260001', 1, 1560.00, 1000.00, 560.00, 5, 12, 1, '2026-01-15 10:00:00'),
(2, 'DS20260002', 1, 890.00, 500.00, 390.00, 3, 8, 1, '2026-02-20 14:30:00');

-- 分销关系
INSERT INTO distributor_relation (distributor_id, customer_id, level) VALUES
(1, 2, 1),
(1, 3, 1),
(1, 4, 2),
(2, 3, 1);

-- 分销佣金记录
INSERT INTO distributor_commission (commission_no, distributor_id, order_id, order_no, customer_id, commission_level, commission_rate, order_amount, commission_amount, status, settle_time) VALUES
('COM20260420001', 1, 2, 'ORD202604200002', 2, 1, 0.1000, 549.00, 54.90, 1, '2026-04-20 12:00:00'),
('COM202604200002', 1, 4, 'ORD202604210001', 3, 1, 0.1000, 799.00, 79.90, 1, '2026-04-21 11:00:00'),
('COM202604210001', 2, 4, 'ORD202604210001', 3, 1, 0.1000, 799.00, 79.90, 0, NULL);

-- ============================================
-- 更新商品表的供应商信息
-- ============================================
UPDATE product SET supplier_id = 1, cost_price = 15.00 WHERE id = 1;
UPDATE product SET supplier_id = 1, cost_price = 180.00 WHERE id = 2;
UPDATE product SET supplier_id = 2, cost_price = 120.00 WHERE id = 3;
UPDATE product SET supplier_id = 2, cost_price = 280.00 WHERE id = 4;
UPDATE product SET supplier_id = 1, cost_price = 8.00 WHERE id = 5;
