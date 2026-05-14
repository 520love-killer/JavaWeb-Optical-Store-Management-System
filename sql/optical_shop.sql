DROP DATABASE IF EXISTS optical_shop;
CREATE DATABASE optical_shop DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE optical_shop;

CREATE TABLE employee (
    employee_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '员工ID',
    employee_name VARCHAR(50) NOT NULL COMMENT '员工姓名',
    username VARCHAR(50) NOT NULL COMMENT '登录用户名',
    password VARCHAR(100) NOT NULL COMMENT '登录密码',
    role VARCHAR(30) NOT NULL COMMENT '角色：ADMIN/STAFF/OPTOMETRIST/MANAGER',
    phone VARCHAR(30) COMMENT '手机号',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/DISABLED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_employee_username (username)
) COMMENT='员工表';

CREATE TABLE product (
    product_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '商品ID',
    product_code VARCHAR(50) NOT NULL COMMENT '商品编码',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称',
    category VARCHAR(30) NOT NULL COMMENT '类别：FRAME/LENS/CONTACT/CARE/SUNGLASSES/ACCESSORY',
    brand VARCHAR(50) COMMENT '品牌',
    model VARCHAR(50) COMMENT '型号',
    refractive_index VARCHAR(30) COMMENT '折射率',
    cost_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '成本价',
    sale_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '销售价',
    member_price DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '会员价',
    barcode VARCHAR(80) COMMENT '条形码',
    expiry_date DATE COMMENT '有效期',
    batch_no VARCHAR(50) COMMENT '批号',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/DISABLED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_product_code (product_code),
    KEY idx_product_name (product_name),
    KEY idx_product_category (category),
    KEY idx_product_brand (brand)
) COMMENT='商品表';

CREATE TABLE inventory (
    inventory_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '库存ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    batch_no VARCHAR(50) NOT NULL DEFAULT 'DEFAULT' COMMENT '批号',
    quantity INT NOT NULL DEFAULT 0 COMMENT '库存数量',
    expiry_date DATE COMMENT '有效期',
    in_date DATE COMMENT '入库日期',
    location VARCHAR(50) COMMENT '库位',
    status VARCHAR(20) NOT NULL DEFAULT 'NORMAL' COMMENT '状态：NORMAL/FROZEN/NEAR_EXPIRY',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_inventory_product (product_id),
    KEY idx_inventory_batch (batch_no),
    KEY idx_inventory_expiry (expiry_date),
    CONSTRAINT fk_inventory_product FOREIGN KEY (product_id) REFERENCES product(product_id)
) COMMENT='库存表';

CREATE TABLE customer (
    customer_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '客户ID',
    customer_name VARCHAR(50) NOT NULL COMMENT '客户姓名',
    phone VARCHAR(30) COMMENT '手机号',
    gender VARCHAR(10) COMMENT '性别',
    age INT COMMENT '年龄',
    member_level VARCHAR(20) NOT NULL DEFAULT 'LEVEL1' COMMENT '会员等级',
    points INT NOT NULL DEFAULT 0 COMMENT '积分',
    right_degree DECIMAL(6,2) COMMENT '右眼度数',
    left_degree DECIMAL(6,2) COMMENT '左眼度数',
    pd DECIMAL(6,2) COMMENT '瞳距',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_customer_name (customer_name),
    KEY idx_customer_phone (phone)
) COMMENT='客户表';

CREATE TABLE prescription (
    prescription_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '验光单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    optometrist_id BIGINT NOT NULL COMMENT '验光师ID',
    prescription_date DATE NOT NULL COMMENT '验光日期',
    right_degree DECIMAL(6,2) COMMENT '右眼球镜',
    left_degree DECIMAL(6,2) COMMENT '左眼球镜',
    right_astigmatism DECIMAL(6,2) COMMENT '右眼散光',
    left_astigmatism DECIMAL(6,2) COMMENT '左眼散光',
    right_axis INT COMMENT '右眼轴位',
    left_axis INT COMMENT '左眼轴位',
    pd DECIMAL(6,2) COMMENT '瞳距',
    result VARCHAR(255) COMMENT '验光结果',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_prescription_customer (customer_id),
    CONSTRAINT fk_prescription_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT fk_prescription_employee FOREIGN KEY (optometrist_id) REFERENCES employee(employee_id)
) COMMENT='验光记录表';

CREATE TABLE sale_order (
    sale_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '销售订单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    sale_date DATETIME NOT NULL COMMENT '销售时间',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '订单总额',
    discount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '优惠金额',
    paid_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '实付金额',
    payment_method VARCHAR(20) NOT NULL COMMENT '支付方式',
    status VARCHAR(20) NOT NULL DEFAULT 'PAID' COMMENT '状态：PAID/CANCELLED/REFUNDED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_sale_customer (customer_id),
    KEY idx_sale_employee (employee_id),
    KEY idx_sale_date (sale_date),
    CONSTRAINT fk_sale_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id),
    CONSTRAINT fk_sale_employee FOREIGN KEY (employee_id) REFERENCES employee(employee_id)
) COMMENT='销售订单表';

CREATE TABLE sale_order_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    sale_id BIGINT NOT NULL COMMENT '销售订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    product_name VARCHAR(100) NOT NULL COMMENT '商品名称快照',
    quantity INT NOT NULL COMMENT '数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    subtotal DECIMAL(12,2) NOT NULL COMMENT '小计',
    KEY idx_sale_detail_sale (sale_id),
    KEY idx_sale_detail_product (product_id),
    CONSTRAINT fk_sale_detail_sale FOREIGN KEY (sale_id) REFERENCES sale_order(sale_id),
    CONSTRAINT fk_sale_detail_product FOREIGN KEY (product_id) REFERENCES product(product_id)
) COMMENT='销售订单明细表';

CREATE TABLE supplier (
    supplier_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '供应商ID',
    supplier_name VARCHAR(100) NOT NULL COMMENT '供应商名称',
    contact_name VARCHAR(50) COMMENT '联系人',
    phone VARCHAR(30) COMMENT '电话',
    address VARCHAR(255) COMMENT '地址',
    license VARCHAR(100) COMMENT '资质证照',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态：ACTIVE/DISABLED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_supplier_name (supplier_name)
) COMMENT='供应商表';

CREATE TABLE purchase_order (
    purchase_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '采购订单ID',
    supplier_id BIGINT NOT NULL COMMENT '供应商ID',
    employee_id BIGINT NOT NULL COMMENT '员工ID',
    purchase_date DATETIME NOT NULL COMMENT '采购日期',
    total_amount DECIMAL(12,2) NOT NULL DEFAULT 0.00 COMMENT '采购总额',
    status VARCHAR(20) NOT NULL DEFAULT 'STORED' COMMENT '状态：CREATED/STORED/CANCELLED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_purchase_supplier (supplier_id),
    KEY idx_purchase_employee (employee_id),
    CONSTRAINT fk_purchase_supplier FOREIGN KEY (supplier_id) REFERENCES supplier(supplier_id),
    CONSTRAINT fk_purchase_employee FOREIGN KEY (employee_id) REFERENCES employee(employee_id)
) COMMENT='采购订单表';

CREATE TABLE purchase_order_detail (
    detail_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '明细ID',
    purchase_id BIGINT NOT NULL COMMENT '采购订单ID',
    product_id BIGINT NOT NULL COMMENT '商品ID',
    quantity INT NOT NULL COMMENT '采购数量',
    purchase_price DECIMAL(10,2) NOT NULL COMMENT '采购单价',
    subtotal DECIMAL(12,2) NOT NULL COMMENT '小计',
    KEY idx_purchase_detail_purchase (purchase_id),
    KEY idx_purchase_detail_product (product_id),
    CONSTRAINT fk_purchase_detail_purchase FOREIGN KEY (purchase_id) REFERENCES purchase_order(purchase_id),
    CONSTRAINT fk_purchase_detail_product FOREIGN KEY (product_id) REFERENCES product(product_id)
) COMMENT='采购订单明细表';

CREATE TABLE after_sale_service (
    service_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '售后ID',
    sale_id BIGINT COMMENT '销售订单ID',
    customer_id BIGINT NOT NULL COMMENT '客户ID',
    service_type VARCHAR(20) NOT NULL COMMENT '售后类型',
    repair_content VARCHAR(255) COMMENT '维修内容',
    process_result VARCHAR(255) COMMENT '处理结果',
    service_date DATE NOT NULL COMMENT '售后日期',
    status VARCHAR(20) NOT NULL DEFAULT 'PROCESSING' COMMENT '状态：PROCESSING/DONE/CANCELLED',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    KEY idx_service_sale (sale_id),
    KEY idx_service_customer (customer_id),
    CONSTRAINT fk_service_sale FOREIGN KEY (sale_id) REFERENCES sale_order(sale_id),
    CONSTRAINT fk_service_customer FOREIGN KEY (customer_id) REFERENCES customer(customer_id)
) COMMENT='售后服务表';

CREATE TABLE system_log (
    log_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    employee_id BIGINT COMMENT '员工ID',
    username VARCHAR(50) COMMENT '用户名',
    operation VARCHAR(100) COMMENT '操作名称',
    method VARCHAR(20) COMMENT '请求方式',
    request_url VARCHAR(255) COMMENT '请求地址',
    ip VARCHAR(50) COMMENT 'IP地址',
    remark VARCHAR(255) COMMENT '备注',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    KEY idx_log_employee (employee_id),
    KEY idx_log_time (create_time)
) COMMENT='系统日志表';

INSERT INTO employee (employee_name, username, password, role, phone, status) VALUES
('系统管理员', 'admin', '123456', 'ADMIN', '13800000001', 'ACTIVE'),
('门店店员', 'staff', '123456', 'STAFF', '13800000002', 'ACTIVE'),
('验光师', 'opt', '123456', 'OPTOMETRIST', '13800000003', 'ACTIVE'),
('门店店长', 'manager', '123456', 'MANAGER', '13800000004', 'ACTIVE');

INSERT INTO product (product_code, product_name, category, brand, model, refractive_index, cost_price, sale_price, member_price, barcode, expiry_date, batch_no, status) VALUES
('FRM-001', '经典商务钛架', 'FRAME', '明眸', 'M1001', NULL, 120.00, 399.00, 359.00, '690000000001', NULL, 'F202605', 'ACTIVE'),
('FRM-002', '轻盈学生镜框', 'FRAME', '清视', 'S2001', NULL, 80.00, 259.00, 229.00, '690000000002', NULL, 'F202605', 'ACTIVE'),
('LEN-001', '1.60 非球面镜片', 'LENS', '明月', 'A160', '1.60', 60.00, 199.00, 179.00, '690000000003', NULL, 'L202605', 'ACTIVE'),
('LEN-002', '1.67 防蓝光镜片', 'LENS', '依视路', 'B167', '1.67', 180.00, 599.00, 539.00, '690000000004', NULL, 'L202605', 'ACTIVE'),
('CON-001', '日抛隐形眼镜 30片', 'CONTACT', '海昌', 'D30', NULL, 55.00, 129.00, 119.00, '690000000005', '2026-06-20', 'C202605', 'ACTIVE'),
('CARE-001', '多功能护理液 500ml', 'CARE', '博士伦', 'R500', NULL, 25.00, 69.00, 59.00, '690000000006', '2026-06-01', 'R202605', 'ACTIVE'),
('SUN-001', '偏光太阳镜', 'SUNGLASSES', '暴龙', 'P800', NULL, 150.00, 499.00, 459.00, '690000000007', NULL, 'S202605', 'ACTIVE'),
('ACC-001', '眼镜清洁布', 'ACCESSORY', '门店通用', 'CLOTH', NULL, 2.00, 10.00, 8.00, '690000000008', NULL, 'A202605', 'ACTIVE');

INSERT INTO inventory (product_id, batch_no, quantity, expiry_date, in_date, location, status) VALUES
(1, 'F202605', 20, NULL, CURDATE(), 'A-01', 'NORMAL'),
(2, 'F202605', 4, NULL, CURDATE(), 'A-02', 'NORMAL'),
(3, 'L202605', 30, NULL, CURDATE(), 'B-01', 'NORMAL'),
(4, 'L202605', 12, NULL, CURDATE(), 'B-02', 'NORMAL'),
(5, 'C202605', 5, '2026-06-20', CURDATE(), 'C-01', 'NEAR_EXPIRY'),
(6, 'R202605', 3, '2026-06-01', CURDATE(), 'C-02', 'NEAR_EXPIRY'),
(7, 'S202605', 9, NULL, CURDATE(), 'A-03', 'NORMAL'),
(8, 'A202605', 100, NULL, CURDATE(), 'D-01', 'NORMAL');

INSERT INTO customer (customer_name, phone, gender, age, member_level, points, right_degree, left_degree, pd) VALUES
('张三', '13900000001', '男', 21, 'LEVEL2', 120, -2.50, -2.75, 62.00),
('李四', '13900000002', '女', 23, 'LEVEL1', 40, -1.25, -1.00, 61.00),
('王五', '13900000003', '男', 35, 'LEVEL3', 500, -4.00, -3.75, 64.00);

INSERT INTO prescription (customer_id, optometrist_id, prescription_date, right_degree, left_degree, right_astigmatism, left_astigmatism, right_axis, left_axis, pd, result, remark) VALUES
(1, 3, CURDATE(), -2.50, -2.75, -0.50, -0.25, 90, 85, 62.00, '近视，建议配 1.60 非球面镜片', '日常学习使用'),
(2, 3, CURDATE(), -1.25, -1.00, 0.00, 0.00, NULL, NULL, 61.00, '轻度近视', '注意用眼休息');

INSERT INTO supplier (supplier_name, contact_name, phone, address, license, status) VALUES
('广州明眸眼镜有限公司', '陈经理', '020-88880001', '广州市越秀区眼镜城 1 号', '粤械备20260001', 'ACTIVE'),
('上海镜片供应中心', '周经理', '021-66660002', '上海市黄浦区镜片路 8 号', '沪械备20260002', 'ACTIVE');

INSERT INTO sale_order (customer_id, employee_id, sale_date, total_amount, discount, paid_amount, payment_method, status) VALUES
(1, 2, NOW(), 598.00, 20.00, 578.00, 'WECHAT', 'PAID');

INSERT INTO sale_order_detail (sale_id, product_id, product_name, quantity, unit_price, subtotal) VALUES
(1, 1, '经典商务钛架', 1, 399.00, 399.00),
(1, 3, '1.60 非球面镜片', 1, 199.00, 199.00);

INSERT INTO purchase_order (supplier_id, employee_id, purchase_date, total_amount, status) VALUES
(1, 1, NOW(), 1800.00, 'STORED');

INSERT INTO purchase_order_detail (purchase_id, product_id, quantity, purchase_price, subtotal) VALUES
(1, 1, 10, 120.00, 1200.00),
(1, 2, 5, 80.00, 400.00),
(1, 8, 100, 2.00, 200.00);

INSERT INTO after_sale_service (sale_id, customer_id, service_type, repair_content, process_result, service_date, status) VALUES
(1, 1, 'ADJUST', '镜架佩戴偏紧，需要调整鼻托和镜腿', '已完成调整，客户确认舒适', CURDATE(), 'DONE');

INSERT INTO system_log (employee_id, username, operation, method, request_url, ip, remark) VALUES
(1, 'admin', '初始化系统数据', 'SYSTEM', '/init', '127.0.0.1', '课程设计测试数据');
