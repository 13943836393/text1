-- 学生宿舍管理系统数据库表结构

-- 宿舍信息表
CREATE TABLE IF NOT EXISTS dormitory (
    dorm_id VARCHAR(20) PRIMARY KEY COMMENT '宿舍编号（如 D1-101）',
    floor_number INT NOT NULL COMMENT '楼层',
    bed_count INT NOT NULL DEFAULT 4 COMMENT '床位数（最大4）',
    price DECIMAL(10,2) NOT NULL COMMENT '单价',
    building_number VARCHAR(20) NOT NULL COMMENT '楼栋号（如 D1）',
    remark VARCHAR(255) COMMENT '备注'
);

-- 学生信息表
CREATE TABLE IF NOT EXISTS student (
    student_id VARCHAR(20) PRIMARY KEY COMMENT '学号（如 2023001）',
    name VARCHAR(50) NOT NULL COMMENT '姓名',
    gender CHAR(1) NOT NULL COMMENT '性别（男/女）',
    age INT NOT NULL COMMENT '年龄',
    department VARCHAR(100) NOT NULL COMMENT '所在院系',
    grade VARCHAR(20) NOT NULL COMMENT '年级（如 2023级）',
    phone VARCHAR(20) COMMENT '电话',
    remark VARCHAR(255) COMMENT '备注'
);

-- 住宿信息表
CREATE TABLE IF NOT EXISTS accommodation (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '住宿记录ID',
    dorm_id VARCHAR(20) NOT NULL COMMENT '宿舍编号',
    student_id VARCHAR(20) NOT NULL COMMENT '学号',
    check_in_date DATE NOT NULL COMMENT '入住日期',
    check_out_date DATE NULL COMMENT '退宿日期',
    payment_status VARCHAR(20) NOT NULL DEFAULT '未缴' COMMENT '缴费状态',
    UNIQUE KEY uk_dorm_student (dorm_id, student_id),
    FOREIGN KEY fk_accommodation_dorm (dorm_id) REFERENCES dormitory(dorm_id),
    FOREIGN KEY fk_accommodation_student (student_id) REFERENCES student(student_id)
);

-- 出入登记表
CREATE TABLE IF NOT EXISTS entry_exit (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记录ID',
    student_id VARCHAR(20) NOT NULL COMMENT '学号',
    entry_type CHAR(1) NOT NULL COMMENT '出入类型（入/出）',
    record_time DATETIME NOT NULL COMMENT '登记时间',
    recorder VARCHAR(50) COMMENT '登记人',
    FOREIGN KEY fk_entryexit_student (student_id) REFERENCES student(student_id)
);

-- 创建索引
CREATE INDEX idx_dorm_building ON dormitory(building_number);
CREATE INDEX idx_student_name ON student(name);
CREATE INDEX idx_student_department ON student(department);
CREATE INDEX idx_student_grade ON student(grade);
CREATE INDEX idx_accommodation_checkin ON accommodation(check_in_date);
CREATE INDEX idx_accommodation_checkout ON accommodation(check_out_date);
CREATE INDEX idx_entryexit_time ON entry_exit(record_time);

-- 存储过程和触发器定义请参见 procedures_triggers.sql 文件