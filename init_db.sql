-- =====================================================
-- 商品管理系统 数据库初始化脚本
-- 数据库名称：shopp_db
-- 字符集：utf8mb4
-- =====================================================

-- 创建数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS shopp_db
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

-- 使用数据库
USE shopp_db;

-- =====================================================
-- 1. 用户表 (user)
-- 存储系统用户信息，包含管理员和普通用户两种角色
-- =====================================================
DROP TABLE IF EXISTS `user`;
CREATE TABLE `user` (
    `id`          INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID，主键，自增',
    `username`    VARCHAR(50)  NOT NULL UNIQUE COMMENT '用户名，唯一，用于登录',
    `password`    VARCHAR(100) NOT NULL COMMENT '登录密码',
    `role`        VARCHAR(20)  NOT NULL DEFAULT 'user' COMMENT '用户角色：admin-管理员, user-普通用户',
    `real_name`   VARCHAR(50)  DEFAULT NULL COMMENT '用户真实姓名',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '联系电话',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '账户创建时间',
    INDEX idx_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户表';

-- =====================================================
-- 2. 商品分类表 (category)
-- 存储商品分类信息，与商品表一对多关联
-- =====================================================
DROP TABLE IF EXISTS `category`;
CREATE TABLE `category` (
    `id`          INT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID，主键，自增',
    `name`        VARCHAR(50)  NOT NULL UNIQUE COMMENT '分类名称，如"电子产品""食品"等',
    `description` VARCHAR(255) DEFAULT NULL COMMENT '分类描述信息',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '分类创建时间',
    INDEX idx_name (name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类表';

-- =====================================================
-- 3. 商品表 (product)
-- 存储商品详细信息，外键关联分类表
-- =====================================================
DROP TABLE IF EXISTS `product`;
CREATE TABLE `product` (
    `id`          INT AUTO_INCREMENT PRIMARY KEY COMMENT '商品ID，主键，自增',
    `name`        VARCHAR(100)   NOT NULL COMMENT '商品名称',
    `description` TEXT           DEFAULT NULL COMMENT '商品详细描述',
    `price`       DECIMAL(10,2)  NOT NULL COMMENT '商品单价，精确到分',
    `stock`       INT            NOT NULL DEFAULT 0 COMMENT '库存数量',
    `category_id` INT            DEFAULT NULL COMMENT '所属分类ID，外键关联category表',
    `image_url`   VARCHAR(255)   DEFAULT NULL COMMENT '商品图片URL',
    `status`      VARCHAR(20)    NOT NULL DEFAULT 'on_sale' COMMENT '商品状态：on_sale-在售, off_sale-下架',
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '商品创建时间',
    INDEX idx_name (name),
    INDEX idx_category (category_id),
    INDEX idx_status (status),
    CONSTRAINT fk_product_category FOREIGN KEY (category_id) REFERENCES category(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品信息表';

-- =====================================================
-- 4. 订单表 (order_info)
-- 存储用户订单信息，外键关联用户表和商品表
-- =====================================================
DROP TABLE IF EXISTS `order_info`;
CREATE TABLE `order_info` (
    `id`          INT AUTO_INCREMENT PRIMARY KEY COMMENT '订单ID，主键，自增',
    `user_id`     INT            NOT NULL COMMENT '下单用户ID，外键关联user表',
    `product_id`  INT            NOT NULL COMMENT '商品ID，外键关联product表',
    `quantity`    INT            NOT NULL DEFAULT 1 COMMENT '购买数量',
    `total_price` DECIMAL(10,2)  NOT NULL COMMENT '订单总价 = 单价 × 数量',
    `status`      VARCHAR(20)    NOT NULL DEFAULT 'pending' COMMENT '订单状态：pending-待处理, paid-已支付, shipped-已发货, completed-已完成, cancelled-已取消',
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '订单创建时间',
    INDEX idx_user (user_id),
    INDEX idx_product (product_id),
    INDEX idx_status (status),
    INDEX idx_create_time (create_time),
    CONSTRAINT fk_order_user    FOREIGN KEY (user_id)    REFERENCES `user`(id)    ON DELETE CASCADE,
    CONSTRAINT fk_order_product FOREIGN KEY (product_id) REFERENCES product(id)   ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单信息表';

-- =====================================================
-- 插入初始测试数据
-- =====================================================

-- 插入管理员账户（用户名：admin，密码：admin123）
INSERT INTO `user` (username, password, role, real_name, phone) VALUES
('shimian',  '123456',   'admin', '系统管理员', '13800000001'),
('zhangsan', '123456',   'user',  '张三',      '13800000002'),
('lisi',     '123456',   'user',  '李四',      '13800000003'),
('wangwu',   '123456',   'user',  '王五',      '13800000004');

-- 插入商品分类数据
INSERT INTO `category` (name, description) VALUES
('电子产品', '手机、电脑、配件等电子类产品'),
('食品饮料', '零食、饮料、生鲜等食品类'),
('服装鞋帽', '衣服、鞋子、帽子等服饰类'),
('家居用品', '家具、厨具、装饰等家居类'),
('图书音像', '书籍、音乐、影视等文化产品');

-- 插入商品数据（image_url指向本地图片目录，图片存放在src/main/resources/static/images/）
INSERT INTO `product` (name, description, price, stock, category_id, image_url, status) VALUES
('iPhone 15',           '苹果最新款智能手机，A17芯片',              5999.00,  50, 1, 'images/ipone15.png',              'on_sale'),
('MacBook Pro 14',      '苹果笔记本电脑，M3芯片',                   14999.00, 20, 1, 'images/MacBook Pro 14.png',       'on_sale'),
('华为Mate 60 Pro',      '华为旗舰手机，卫星通信',                    6999.00,  30, 1, 'images/华为Mate 60 Pro.png',      'on_sale'),
('AirPods Pro 2',       '苹果主动降噪耳机',                         1899.00,  100, 1, 'images/AirPods Pro 2.png',        'on_sale'),
('三只松鼠坚果礼盒',      '混合坚果大礼包，1000g',                     89.00,   200, 2, 'images/三只松鼠坚果礼盒.png',      'on_sale'),
('农夫山泉矿泉水',        '天然矿泉水，550ml×24瓶',                    48.00,   500, 2, 'images/农夫山泉矿泉水.png',        'on_sale'),
('Nike运动鞋',           'Air Max系列，轻便舒适',                     899.00,   80, 3, 'images/Nike运动鞋.png',           'on_sale'),
('简约T恤',              '纯棉白色短袖T恤，男女同款',                  79.00,   150, 3, 'images/简约T恤.png',              'on_sale'),
('折叠桌',               '便携折叠桌，家用办公两用',                     199.00,   60, 4, 'images/折叠桌.png',               'on_sale'),
('《Java编程思想》',      '计算机经典书籍，Java入门必读',                99.00,   120, 5, 'images/《Java编程思想》.png',      'on_sale'),
('《数据结构与算法》',     '算法入门经典教材',                          79.00,   100, 5, 'images/《数据结构与算法》.png',    'on_sale'),
('无线鼠标',              '罗技无线蓝牙鼠标',                          149.00,   90, 1, 'images/无线鼠标.png',             'on_sale');

-- 插入测试订单数据
INSERT INTO `order_info` (user_id, product_id, quantity, total_price, status) VALUES
(2, 1, 1, 5999.00, 'completed'),
(2, 4, 2, 3798.00, 'paid'),
(3, 3, 1, 6999.00, 'shipped'),
(3, 5, 3, 267.00,  'completed'),
(4, 2, 1, 14999.00,'pending'),
(4, 7, 1, 899.00,  'paid');
