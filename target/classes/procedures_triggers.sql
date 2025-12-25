-- 存储过程和触发器

-- 1. 存储过程：计算某个宿舍的入住人数
DELIMITER //

CREATE PROCEDURE GetDormitoryOccupancy(IN dorm_id_param VARCHAR(20), OUT occupancy_count INT)
BEGIN
    SELECT COUNT(*) INTO occupancy_count
    FROM accommodation 
    WHERE dorm_id = dorm_id_param AND check_out_date IS NULL;
END //

-- 2. 存储过程：计算某栋楼的入住详情
CREATE PROCEDURE GetBuildingOccupancyDetails(IN building_num VARCHAR(20))
BEGIN
    SELECT 
        d.dorm_id,
        d.floor_number,
        d.bed_count,
        COALESCE(occupancy.current_occupancy, 0) AS current_occupancy,
        (d.bed_count - COALESCE(occupancy.current_occupancy, 0)) AS free_beds
    FROM dormitory d
    LEFT JOIN (
        SELECT 
            dorm_id, 
            COUNT(*) AS current_occupancy
        FROM accommodation 
        WHERE check_out_date IS NULL
        GROUP BY dorm_id
    ) occupancy ON d.dorm_id = occupancy.dorm_id
    WHERE d.building_number = building_num
    ORDER BY d.floor_number, d.dorm_id;
END //

-- 3. 存储过程：获取学生的住宿历史
CREATE PROCEDURE GetStudentAccommodationHistory(IN student_id_param VARCHAR(20))
BEGIN
    SELECT 
        a.dorm_id,
        d.building_number,
        a.check_in_date,
        a.check_out_date,
        a.payment_status,
        CASE 
            WHEN a.check_out_date IS NULL THEN '当前住宿' 
            ELSE '历史住宿' 
        END AS status
    FROM accommodation a
    JOIN dormitory d ON a.dorm_id = d.dorm_id
    WHERE a.student_id = student_id_param
    ORDER BY a.check_in_date DESC;
END //

-- 4. 触发器：当学生退宿时自动更新退宿日期为当前日期
CREATE TRIGGER update_checkout_date 
BEFORE UPDATE ON accommodation
FOR EACH ROW
BEGIN
    -- 如果之前没有退宿日期，而现在有了，则设置为当前日期
    IF OLD.check_out_date IS NULL AND NEW.check_out_date IS NOT NULL THEN
        SET NEW.check_out_date = CURDATE();
    END IF;
END //

-- 5. 触发器：防止超出宿舍床位数的入住安排
CREATE TRIGGER check_bed_availability 
BEFORE INSERT ON accommodation
FOR EACH ROW
BEGIN
    DECLARE current_occupancy INT DEFAULT 0;
    DECLARE max_capacity INT DEFAULT 0;
    
    -- 获取目标宿舍当前入住人数
    SELECT COUNT(*) INTO current_occupancy
    FROM accommodation 
    WHERE dorm_id = NEW.dorm_id AND check_out_date IS NULL;
    
    -- 获取宿舍最大床位数
    SELECT bed_count INTO max_capacity
    FROM dormitory 
    WHERE dorm_id = NEW.dorm_id;
    
    -- 如果当前入住人数已达到床位上限，则抛出错误
    IF current_occupancy >= max_capacity THEN
        SIGNAL SQLSTATE '45000' 
        SET MESSAGE_TEXT = '宿舍床位已满，无法安排更多学生入住';
    END IF;
END //

DELIMITER ;