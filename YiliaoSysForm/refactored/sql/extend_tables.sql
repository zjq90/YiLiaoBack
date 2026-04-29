-- 扩展医疗后台管理系统数据库
-- 新增功能模块的表结构

USE yiliao_sys;

-- ============================================
-- 1. 文章管理模块
-- ============================================

-- 文章分类表
CREATE TABLE IF NOT EXISTS article_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    parent_id BIGINT DEFAULT 0 COMMENT '父分类ID',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_parent_id (parent_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章分类表';

-- 文章表
CREATE TABLE IF NOT EXISTS article (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文章ID',
    category_id BIGINT COMMENT '分类ID',
    title VARCHAR(200) NOT NULL COMMENT '文章标题',
    summary VARCHAR(500) COMMENT '文章摘要',
    content LONGTEXT COMMENT '文章内容',
    cover_image VARCHAR(255) COMMENT '封面图片',
    author VARCHAR(50) COMMENT '作者',
    source VARCHAR(100) COMMENT '来源',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    is_top INT DEFAULT 0 COMMENT '是否置顶: 0-否 1-是',
    is_hot INT DEFAULT 0 COMMENT '是否热门: 0-否 1-是',
    status INT DEFAULT 0 COMMENT '状态: 0-草稿 1-已发布 2-下架',
    publish_time TIMESTAMP NULL COMMENT '发布时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_category_id (category_id),
    INDEX idx_status (status),
    INDEX idx_is_top (is_top),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- 文件上传记录表
CREATE TABLE IF NOT EXISTS file_upload (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文件ID',
    file_name VARCHAR(255) NOT NULL COMMENT '原始文件名',
    file_path VARCHAR(500) NOT NULL COMMENT '文件存储路径',
    file_size BIGINT COMMENT '文件大小(字节)',
    file_type VARCHAR(50) COMMENT '文件类型',
    file_ext VARCHAR(20) COMMENT '文件扩展名',
    module VARCHAR(50) COMMENT '所属模块',
    business_id BIGINT COMMENT '关联业务ID',
    upload_admin_id BIGINT COMMENT '上传管理员ID',
    upload_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_module (module),
    INDEX idx_business_id (business_id),
    INDEX idx_upload_time (upload_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文件上传记录表';

-- ============================================
-- 2. 交易统计模块
-- ============================================

-- 订单表
CREATE TABLE IF NOT EXISTS orders (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL UNIQUE COMMENT '订单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    supplier_id BIGINT COMMENT '供应商ID',
    total_amount DECIMAL(12,2) NOT NULL COMMENT '订单总金额',
    discount_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '优惠金额',
    pay_amount DECIMAL(12,2) NOT NULL COMMENT '实付金额',
    freight_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '运费金额',
    order_type INT DEFAULT 0 COMMENT '订单类型: 0-普通订单 1-秒杀订单 2-砍价订单',
    promotion_id BIGINT COMMENT '活动ID',
    status INT DEFAULT 0 COMMENT '订单状态: 0-待支付 1-待发货 2-待收货 3-已完成 4-已取消 5-退款中 6-已退款',
    pay_status INT DEFAULT 0 COMMENT '支付状态: 0-未支付 1-已支付 2-已退款',
    pay_time TIMESTAMP NULL COMMENT '支付时间',
    delivery_time TIMESTAMP NULL COMMENT '发货时间',
    receive_time TIMESTAMP NULL COMMENT '收货时间',
    cancel_time TIMESTAMP NULL COMMENT '取消时间',
    finish_time TIMESTAMP NULL COMMENT '完成时间',
    receiver_name VARCHAR(50) COMMENT '收货人姓名',
    receiver_phone VARCHAR(20) COMMENT '收货人电话',
    receiver_address VARCHAR(255) COMMENT '收货地址',
    remark VARCHAR(500) COMMENT '订单备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_order_no (order_no),
    INDEX idx_customer_id (customer_id),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_status (status),
    INDEX idx_pay_status (pay_status),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

-- 订单明细表
CREATE TABLE IF NOT EXISTS order_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) COMMENT '商品名称',
    product_image VARCHAR(255) COMMENT '商品图片',
    product_price DECIMAL(10,2) COMMENT '商品价格',
    quantity INT NOT NULL COMMENT '购买数量',
    amount DECIMAL(12,2) NOT NULL COMMENT '小计金额',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no),
    INDEX idx_product_id (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';

-- 支付记录表
CREATE TABLE IF NOT EXISTS payment (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '支付记录ID',
    payment_no VARCHAR(50) NOT NULL UNIQUE COMMENT '支付流水号',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    payment_method VARCHAR(20) COMMENT '支付方式: alipay-支付宝 wechat-微信 balance-余额',
    amount DECIMAL(12,2) NOT NULL COMMENT '支付金额',
    status INT DEFAULT 0 COMMENT '状态: 0-待支付 1-已支付 2-已退款',
    third_party_no VARCHAR(100) COMMENT '第三方支付单号',
    pay_time TIMESTAMP NULL COMMENT '支付时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_order_id (order_id),
    INDEX idx_order_no (order_no),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='支付记录表';

-- ============================================
-- 3. 营销活动模块 - 扩展
-- ============================================

-- 砍价活动记录表
CREATE TABLE IF NOT EXISTS bargain_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    promotion_id BIGINT NOT NULL COMMENT '活动ID',
    customer_id BIGINT NOT NULL COMMENT '发起砍价用户ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    current_price DECIMAL(10,2) COMMENT '当前砍后价格',
    min_price DECIMAL(10,2) COMMENT '最低价格',
    bargain_count INT DEFAULT 0 COMMENT '砍价次数',
    end_time TIMESTAMP NULL COMMENT '砍价结束时间',
    status INT DEFAULT 0 COMMENT '状态: 0-进行中 1-砍价成功 2-砍价失败 3-已购买',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_promotion_id (promotion_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='砍价活动记录表';

-- 砍价助力记录表
CREATE TABLE IF NOT EXISTS bargain_helper (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '助力ID',
    bargain_record_id BIGINT NOT NULL COMMENT '砍价记录ID',
    helper_id BIGINT NOT NULL COMMENT '助力用户ID',
    bargain_amount DECIMAL(10,2) NOT NULL COMMENT '助力砍价金额',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_bargain_record_id (bargain_record_id),
    INDEX idx_helper_id (helper_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='砍价助力记录表';

-- ============================================
-- 4. 会员管理模块
-- ============================================

-- 会员分组表
CREATE TABLE IF NOT EXISTS member_group (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分组ID',
    name VARCHAR(50) NOT NULL COMMENT '分组名称',
    description VARCHAR(255) COMMENT '分组描述',
    sort INT DEFAULT 0 COMMENT '排序',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员分组表';

-- 会员标签表
CREATE TABLE IF NOT EXISTS member_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    name VARCHAR(50) NOT NULL COMMENT '标签名称',
    tag_color VARCHAR(20) DEFAULT '#1890ff' COMMENT '标签颜色',
    description VARCHAR(255) COMMENT '标签描述',
    sort INT DEFAULT 0 COMMENT '排序',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员标签表';

-- 会员等级表
CREATE TABLE IF NOT EXISTS member_level (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '等级ID',
    name VARCHAR(50) NOT NULL COMMENT '等级名称',
    level INT NOT NULL COMMENT '等级值',
    min_points INT DEFAULT 0 COMMENT '最低积分',
    max_points INT COMMENT '最高积分',
    discount_rate DECIMAL(3,2) DEFAULT 1.00 COMMENT '折扣率(如0.95表示95折)',
    description VARCHAR(255) COMMENT '等级描述',
    icon VARCHAR(255) COMMENT '等级图标',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_level (level),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='会员等级表';

-- 客户-标签关联表
CREATE TABLE IF NOT EXISTS customer_tag_rel (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关联ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    tag_id BIGINT NOT NULL COMMENT '标签ID',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_customer_tag (customer_id, tag_id),
    INDEX idx_customer_id (customer_id),
    INDEX idx_tag_id (tag_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户-标签关联表';

-- 积分记录表
CREATE TABLE IF NOT EXISTS points_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    points INT NOT NULL COMMENT '积分变动值(正为增加,负为减少)',
    balance_points INT COMMENT '变动后积分余额',
    type INT NOT NULL COMMENT '类型: 1-消费获得 2-签到获得 3-活动奖励 4-消费抵扣 5-系统调整',
    business_id BIGINT COMMENT '关联业务ID',
    business_no VARCHAR(50) COMMENT '关联业务编号',
    remark VARCHAR(255) COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_type (type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='积分记录表';

-- 账户流水表
CREATE TABLE IF NOT EXISTS account_transaction (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '流水ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    transaction_no VARCHAR(50) NOT NULL UNIQUE COMMENT '流水号',
    type INT NOT NULL COMMENT '类型: 1-充值 2-消费 3-退款 4-提现 5-分销佣金 6-活动奖励',
    amount DECIMAL(12,2) NOT NULL COMMENT '变动金额(正为增加,负为减少)',
    balance DECIMAL(12,2) COMMENT '变动后余额',
    business_id BIGINT COMMENT '关联业务ID',
    business_no VARCHAR(50) COMMENT '关联业务编号',
    remark VARCHAR(255) COMMENT '备注',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_type (type),
    INDEX idx_transaction_no (transaction_no),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='账户流水表';

-- 提现配置表
CREATE TABLE IF NOT EXISTS withdrawal_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    min_amount DECIMAL(10,2) DEFAULT 1.00 COMMENT '最低提现金额',
    max_amount DECIMAL(10,2) DEFAULT 10000.00 COMMENT '最高提现金额',
    daily_limit INT DEFAULT 3 COMMENT '每日提现次数限制',
    fee_rate DECIMAL(5,4) DEFAULT 0.0000 COMMENT '手续费费率',
    min_fee DECIMAL(10,2) DEFAULT 0.00 COMMENT '最低手续费',
    status INT DEFAULT 1 COMMENT '状态: 0-关闭提现 1-开启提现',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='提现配置表';

-- 奖励配置表
CREATE TABLE IF NOT EXISTS reward_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    reward_type VARCHAR(50) NOT NULL COMMENT '奖励类型: register-注册奖励 first_order-首单奖励 invite-邀请奖励',
    reward_points INT DEFAULT 0 COMMENT '奖励积分',
    reward_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '奖励金额',
    description VARCHAR(255) COMMENT '描述',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='奖励配置表';

-- 推广人记录表
CREATE TABLE IF NOT EXISTS referrer_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '记录ID',
    customer_id BIGINT NOT NULL COMMENT '被推广人ID',
    referrer_id BIGINT NOT NULL COMMENT '推广人ID',
    reward_amount DECIMAL(10,2) DEFAULT 0.00 COMMENT '获得奖励金额',
    reward_points INT DEFAULT 0 COMMENT '获得奖励积分',
    status INT DEFAULT 0 COMMENT '状态: 0-待奖励 1-已奖励',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_referrer_id (referrer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='推广人记录表';

-- ============================================
-- 5. 供应商管理模块
-- ============================================

-- 供应商表
CREATE TABLE IF NOT EXISTS supplier (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '供应商ID',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    contact_name VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    contact_email VARCHAR(100) COMMENT '联系邮箱',
    address VARCHAR(255) COMMENT '地址',
    license_no VARCHAR(50) COMMENT '营业执照号',
    license_image VARCHAR(255) COMMENT '营业执照图片',
    bank_name VARCHAR(50) COMMENT '开户银行',
    bank_account VARCHAR(30) COMMENT '银行账号',
    bank_account_name VARCHAR(50) COMMENT '账户名称',
    settlement_rate DECIMAL(5,4) DEFAULT 0.9500 COMMENT '结算费率(如0.95表示平台抽成5%)',
    balance DECIMAL(12,2) DEFAULT 0.00 COMMENT '可结算余额',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted INT DEFAULT 0 COMMENT '删除标记: 0-未删除 1-已删除',
    INDEX idx_status (status),
    INDEX idx_supplier_name (supplier_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商表';

-- 供应商结算表
CREATE TABLE IF NOT EXISTS supplier_settlement (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '结算ID',
    settlement_no VARCHAR(50) NOT NULL UNIQUE COMMENT '结算单号',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    start_date DATE COMMENT '结算起始日期',
    end_date DATE COMMENT '结算结束日期',
    order_count INT DEFAULT 0 COMMENT '订单数量',
    total_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '订单总金额',
    platform_fee DECIMAL(12,2) DEFAULT 0.00 COMMENT '平台服务费',
    settlement_amount DECIMAL(12,2) DEFAULT 0.00 COMMENT '实际结算金额',
    bank_name VARCHAR(50) COMMENT '开户银行',
    bank_account VARCHAR(30) COMMENT '银行账号',
    bank_account_name VARCHAR(50) COMMENT '账户名称',
    status INT DEFAULT 0 COMMENT '状态: 0-待审核 1-已通过 2-已拒绝 3-已打款',
    audit_time TIMESTAMP NULL COMMENT '审核时间',
    audit_admin_id BIGINT COMMENT '审核管理员ID',
    audit_remark VARCHAR(255) COMMENT '审核备注',
    pay_time TIMESTAMP NULL COMMENT '打款时间',
    pay_voucher VARCHAR(255) COMMENT '打款凭证',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_settlement_no (settlement_no),
    INDEX idx_supplier_id (supplier_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商结算表';

-- 供应商结算明细表
CREATE TABLE IF NOT EXISTS supplier_settlement_item (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    settlement_id BIGINT NOT NULL COMMENT '结算ID',
    order_id BIGINT NOT NULL COMMENT '订单ID',
    order_no VARCHAR(50) NOT NULL COMMENT '订单号',
    order_amount DECIMAL(12,2) COMMENT '订单金额',
    platform_fee DECIMAL(12,2) COMMENT '平台服务费',
    settlement_amount DECIMAL(12,2) COMMENT '结算金额',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_settlement_id (settlement_id),
    INDEX idx_order_id (order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='供应商结算明细表';

-- ============================================
-- 6. 分销管理模块
-- ============================================

-- 分销员表
CREATE TABLE IF NOT EXISTS distributor (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分销员ID',
    customer_id BIGINT NOT NULL UNIQUE COMMENT '客户ID',
    distributor_no VARCHAR(50) NOT NULL UNIQUE COMMENT '分销员编号',
    level INT DEFAULT 1 COMMENT '分销等级: 1-一级 2-二级 3-三级',
    total_income DECIMAL(12,2) DEFAULT 0.00 COMMENT '累计收益',
    withdraw_income DECIMAL(12,2) DEFAULT 0.00 COMMENT '已提现收益',
    available_income DECIMAL(12,2) DEFAULT 0.00 COMMENT '可提现收益',
    total_team INT DEFAULT 0 COMMENT '团队人数',
    total_orders INT DEFAULT 0 COMMENT '推广订单数',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-正常',
    join_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '加入时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_customer_id (customer_id),
    INDEX idx_distributor_no (distributor_no),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销员表';

-- 分销关系表
CREATE TABLE IF NOT EXISTS distributor_relation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '关系ID',
    distributor_id BIGINT NOT NULL COMMENT '分销员ID',
    customer_id BIGINT NOT NULL COMMENT '下级客户ID',
    level INT DEFAULT 1 COMMENT '层级: 1-直接下级 2-间接下级',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_distributor_id (distributor_id),
    INDEX idx_customer_id (customer_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销关系表';

-- 分销配置表
CREATE TABLE IF NOT EXISTS distributor_config (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '配置ID',
    is_open INT DEFAULT 1 COMMENT '是否开启分销: 0-关闭 1-开启',
    self_buy INT DEFAULT 1 COMMENT '自购是否返佣: 0-否 1-是',
    max_level INT DEFAULT 2 COMMENT '最大分销层级',
    level1_rate DECIMAL(5,4) DEFAULT 0.1000 COMMENT '一级佣金比例',
    level2_rate DECIMAL(5,4) DEFAULT 0.0500 COMMENT '二级佣金比例',
    level3_rate DECIMAL(5,4) DEFAULT 0.0200 COMMENT '三级佣金比例',
    min_withdraw DECIMAL(10,2) DEFAULT 10.00 COMMENT '最低提现金额',
    status INT DEFAULT 1 COMMENT '状态: 0-禁用 1-启用',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销配置表';

-- 分销佣金记录表
CREATE TABLE IF NOT EXISTS distributor_commission (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '佣金ID',
    commission_no VARCHAR(50) NOT NULL UNIQUE COMMENT '佣金编号',
    distributor_id BIGINT NOT NULL COMMENT '分销员ID',
    order_id BIGINT COMMENT '订单ID',
    order_no VARCHAR(50) COMMENT '订单号',
    customer_id BIGINT COMMENT '购买用户ID',
    commission_level INT COMMENT '佣金层级',
    commission_rate DECIMAL(5,4) COMMENT '佣金比例',
    order_amount DECIMAL(12,2) COMMENT '订单金额',
    commission_amount DECIMAL(12,2) NOT NULL COMMENT '佣金金额',
    status INT DEFAULT 0 COMMENT '状态: 0-待结算 1-已结算 2-已退款',
    settle_time TIMESTAMP NULL COMMENT '结算时间',
    create_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_distributor_id (distributor_id),
    INDEX idx_order_id (order_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分销佣金记录表';

-- ============================================
-- 修改现有表 - 添加字段
-- ============================================

-- 修改客户表 - 添加会员相关字段
ALTER TABLE customer ADD COLUMN IF NOT EXISTS group_id BIGINT COMMENT '分组ID' AFTER balance;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS level_id BIGINT COMMENT '等级ID' AFTER group_id;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS points INT DEFAULT 0 COMMENT '积分' AFTER level_id;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS referrer_id BIGINT COMMENT '推荐人ID' AFTER points;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS birthday DATE COMMENT '生日' AFTER referrer_id;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS register_ip VARCHAR(50) COMMENT '注册IP' AFTER birthday;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS last_login_time TIMESTAMP NULL COMMENT '最后登录时间' AFTER register_ip;
ALTER TABLE customer ADD COLUMN IF NOT EXISTS last_login_ip VARCHAR(50) COMMENT '最后登录IP' AFTER last_login_time;

-- 修改商品表 - 添加供应商字段
ALTER TABLE product ADD COLUMN IF NOT EXISTS supplier_id BIGINT COMMENT '供应商ID' AFTER status;
ALTER TABLE product ADD COLUMN IF NOT EXISTS cost_price DECIMAL(10,2) COMMENT '成本价' AFTER supplier_id;
