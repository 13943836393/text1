-- 宿舍入住详情视图：包含宿舍信息 + 入住学生信息
CREATE OR REPLACE VIEW dormitory_student_view AS
SELECT 
    d.dorm_id AS dorm_id,
    d.floor_number AS floor_number,
    d.bed_count AS bed_count,
    d.price AS price,
    d.building_number AS building_number,
    s.student_id AS student_id,
    s.name AS student_name,
    s.gender AS gender,
    s.department AS department,
    s.grade AS grade,
    a.check_in_date AS check_in_date,
    a.check_out_date AS check_out_date,
    a.payment_status AS payment_status
FROM dormitory d
LEFT JOIN accommodation a ON d.dorm_id = a.dorm_id AND a.check_out_date IS NULL
LEFT JOIN student s ON a.student_id = s.student_id;

-- 学生住宿详情视图：包含学生信息 + 宿舍信息
CREATE OR REPLACE VIEW student_dormitory_view AS
SELECT 
    s.student_id AS student_id,
    s.name AS student_name,
    s.gender AS gender,
    s.age AS age,
    s.department AS department,
    s.grade AS grade,
    d.dorm_id AS dorm_id,
    d.floor_number AS floor_number,
    d.price AS price,
    d.building_number AS building_number,
    a.check_in_date AS check_in_date
FROM student s
LEFT JOIN accommodation a ON s.student_id = a.student_id AND a.check_out_date IS NULL
LEFT JOIN dormitory d ON a.dorm_id = d.dorm_id;

-- 宿舍入住统计视图：基于存储过程的结果集
-- 注意：MySQL视图不能直接调用存储过程，因此这里我们使用函数方式模拟
-- 实际应用中，可以由应用程序调用存储过程获取数据