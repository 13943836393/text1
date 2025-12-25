package com.dorm.repository;

import com.dorm.model.Accommodation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

@Repository
public class AccommodationRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有住宿记录
     *
     * @return 住宿记录列表
     */
    public List<Accommodation> findAll() {
        String sql = "SELECT id, dorm_id, student_id, check_in_date, check_out_date, payment_status FROM accommodation";
        return jdbcTemplate.query(sql, new AccommodationRowMapper());
    }

    /**
     * 根据ID查找住宿记录
     *
     * @param id 记录ID
     * @return 住宿记录
     */
    public Accommodation findById(Long id) {
        String sql = "SELECT id, dorm_id, student_id, check_in_date, check_out_date, payment_status FROM accommodation WHERE id = ?";
        List<Accommodation> accommodations = jdbcTemplate.query(sql, new AccommodationRowMapper(), id);
        return accommodations.isEmpty() ? null : accommodations.get(0);
    }

    /**
     * 根据学生ID查找住宿记录
     *
     * @param studentId 学号
     * @return 住宿记录列表
     */
    public List<Accommodation> findByStudentId(String studentId) {
        String sql = "SELECT id, dorm_id, student_id, check_in_date, check_out_date, payment_status FROM accommodation WHERE student_id = ?";
        return jdbcTemplate.query(sql, new AccommodationRowMapper(), studentId);
    }

    /**
     * 根据宿舍ID查找住宿记录
     *
     * @param dormId 宿舍编号
     * @return 住宿记录列表
     */
    public List<Accommodation> findByDormId(String dormId) {
        String sql = "SELECT id, dorm_id, student_id, check_in_date, check_out_date, payment_status FROM accommodation WHERE dorm_id = ?";
        return jdbcTemplate.query(sql, new AccommodationRowMapper(), dormId);
    }

    /**
     * 查找学生的有效住宿记录
     *
     * @param studentId 学号
     * @return 住宿记录
     */
    public Accommodation findValidAccommodationByStudentId(String studentId) {
        String sql = "SELECT id, dorm_id, student_id, check_in_date, check_out_date, payment_status FROM accommodation WHERE student_id = ? AND check_out_date IS NULL";
        List<Accommodation> accommodations = jdbcTemplate.query(sql, new AccommodationRowMapper(), studentId);
        return accommodations.isEmpty() ? null : accommodations.get(0);
    }

    /**
     * 添加住宿记录
     *
     * @param accommodation 住宿记录
     * @return 影响行数
     */
    public int save(Accommodation accommodation) {
        String sql = "INSERT INTO accommodation (dorm_id, student_id, check_in_date, check_out_date, payment_status) VALUES (?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, accommodation.getDormId(), accommodation.getStudentId(),
                accommodation.getCheckInDate(), accommodation.getCheckOutDate(), accommodation.getPaymentStatus());
    }

    /**
     * 更新住宿记录
     *
     * @param accommodation 住宿记录
     * @return 影响行数
     */
    public int update(Accommodation accommodation) {
        String sql = "UPDATE accommodation SET dorm_id = ?, student_id = ?, check_in_date = ?, check_out_date = ?, payment_status = ? WHERE id = ?";
        return jdbcTemplate.update(sql, accommodation.getDormId(), accommodation.getStudentId(),
                accommodation.getCheckInDate(), accommodation.getCheckOutDate(), accommodation.getPaymentStatus(), accommodation.getId());
    }

    /**
     * 删除住宿记录
     *
     * @param id 记录ID
     * @return 影响行数
     */
    public int deleteById(Long id) {
        String sql = "DELETE FROM accommodation WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    /**
     * 根据宿舍编号和学号查找住宿记录
     *
     * @param dormId    宿舍编号
     * @param studentId 学号
     * @return 住宿记录
     */
    public Accommodation findByDormIdAndStudentId(String dormId, String studentId) {
        String sql = "SELECT id, dorm_id, student_id, check_in_date, check_out_date, payment_status FROM accommodation WHERE dorm_id = ? AND student_id = ?";
        List<Accommodation> accommodations = jdbcTemplate.query(sql, new AccommodationRowMapper(), dormId, studentId);
        return accommodations.isEmpty() ? null : accommodations.get(0);
    }

    /**
     * 根据楼栋号查找住宿记录及学生信息
     *
     * @param buildingNumber 楼栋号
     * @return 住宿记录列表
     */
    public List<AccommodationDetail> findDetailsByBuildingNumber(String buildingNumber) {
        String sql = "SELECT a.id, a.dorm_id, a.student_id, a.check_in_date, a.check_out_date, a.payment_status, " +
                "s.name as student_name, s.gender, s.department, s.grade " +
                "FROM accommodation a " +
                "JOIN dormitory d ON a.dorm_id = d.dorm_id " +
                "JOIN student s ON a.student_id = s.student_id " +
                "WHERE d.building_number = ? AND a.check_out_date IS NULL";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AccommodationDetail detail = new AccommodationDetail();
            detail.setId(rs.getLong("id"));
            detail.setDormId(rs.getString("dorm_id"));
            detail.setStudentId(rs.getString("student_id"));
            detail.setCheckInDate(rs.getObject("check_in_date", LocalDate.class));
            detail.setCheckOutDate(rs.getObject("check_out_date", LocalDate.class));
            detail.setPaymentStatus(rs.getString("payment_status"));
            detail.setStudentName(rs.getString("student_name"));
            detail.setGender(rs.getString("gender"));
            detail.setDepartment(rs.getString("department"));
            detail.setGrade(rs.getString("grade"));
            return detail;
        }, buildingNumber);
    }

    /**
     * 根据学生姓名查找住宿详情
     *
     * @param studentName 学生姓名
     * @return 住宿详情列表
     */
    public List<StudentAccommodationDetail> findStudentAccommodationDetailsByName(String studentName) {
        String sql = "SELECT s.student_id, s.name as student_name, s.gender, s.department, s.grade, " +
                "d.dorm_id, d.floor_number, d.price, d.building_number, " +
                "a.check_in_date, a.payment_status " +
                "FROM student s " +
                "LEFT JOIN accommodation a ON s.student_id = a.student_id AND a.check_out_date IS NULL " +
                "LEFT JOIN dormitory d ON a.dorm_id = d.dorm_id " +
                "WHERE s.name = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            StudentAccommodationDetail detail = new StudentAccommodationDetail();
            detail.setStudentId(rs.getString("student_id"));
            detail.setStudentName(rs.getString("student_name"));
            detail.setGender(rs.getString("gender"));
            detail.setDepartment(rs.getString("department"));
            detail.setGrade(rs.getString("grade"));
            detail.setDormId(rs.getString("dorm_id"));
            if (rs.getObject("floor_number") != null) {
                detail.setFloorNumber(rs.getInt("floor_number"));
            }
            if (rs.getObject("price") != null) {
                detail.setPrice(rs.getBigDecimal("price"));
            }
            detail.setBuildingNumber(rs.getString("building_number"));
            detail.setCheckInDate(rs.getObject("check_in_date", LocalDate.class));
            detail.setPaymentStatus(rs.getString("payment_status"));
            return detail;
        }, studentName);
    }

    /**
     * 根据宿舍ID查找住宿详情
     *
     * @param dormId 宿舍ID
     * @return 住宿详情列表
     */
    public List<DormitoryAccommodationDetail> findDormitoryAccommodationDetailsById(String dormId) {
        String sql = "SELECT d.dorm_id, d.floor_number, d.bed_count, d.price, d.building_number, " +
                "s.student_id, s.name as student_name, s.gender, s.department, s.grade, " +
                "a.check_in_date, a.payment_status " +
                "FROM dormitory d " +
                "LEFT JOIN accommodation a ON d.dorm_id = a.dorm_id AND a.check_out_date IS NULL " +
                "LEFT JOIN student s ON a.student_id = s.student_id " +
                "WHERE d.dorm_id = ?";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            DormitoryAccommodationDetail detail = new DormitoryAccommodationDetail();
            detail.setDormId(rs.getString("dorm_id"));
            detail.setFloorNumber(rs.getInt("floor_number"));
            detail.setBedCount(rs.getInt("bed_count"));
            detail.setPrice(rs.getBigDecimal("price"));
            detail.setBuildingNumber(rs.getString("building_number"));
            detail.setStudentId(rs.getString("student_id"));
            detail.setStudentName(rs.getString("student_name"));
            detail.setGender(rs.getString("gender"));
            detail.setDepartment(rs.getString("department"));
            detail.setGrade(rs.getString("grade"));
            detail.setCheckInDate(rs.getObject("check_in_date", LocalDate.class));
            detail.setPaymentStatus(rs.getString("payment_status"));
            return detail;
        }, dormId);
    }

    private static class AccommodationRowMapper implements RowMapper<Accommodation> {
        @Override
        public Accommodation mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Accommodation accommodation = new Accommodation();
            accommodation.setId(rs.getLong("id"));
            accommodation.setDormId(rs.getString("dorm_id"));
            accommodation.setStudentId(rs.getString("student_id"));
            accommodation.setCheckInDate(rs.getObject("check_in_date", LocalDate.class));
            accommodation.setCheckOutDate(rs.getObject("check_out_date", LocalDate.class));
            accommodation.setPaymentStatus(rs.getString("payment_status"));
            return accommodation;
        }
    }

    public static class AccommodationDetail {
        private Long id;
        private String dormId;
        private String studentId;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private String paymentStatus;
        private String studentName;
        private String gender;
        private String department;
        private String grade;

        // Getters and Setters
        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        public String getDormId() {
            return dormId;
        }

        public void setDormId(String dormId) {
            this.dormId = dormId;
        }

        public String getStudentId() {
            return studentId;
        }

        public void setStudentId(String studentId) {
            this.studentId = studentId;
        }

        public LocalDate getCheckInDate() {
            return checkInDate;
        }

        public void setCheckInDate(LocalDate checkInDate) {
            this.checkInDate = checkInDate;
        }

        public LocalDate getCheckOutDate() {
            return checkOutDate;
        }

        public void setCheckOutDate(LocalDate checkOutDate) {
            this.checkOutDate = checkOutDate;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }
    }

    public static class StudentAccommodationDetail {
        private String studentId;
        private String studentName;
        private String gender;
        private String department;
        private String grade;
        private String dormId;
        private Integer floorNumber;
        private java.math.BigDecimal price;
        private String buildingNumber;
        private LocalDate checkInDate;
        private String paymentStatus;

        // Getters and Setters
        public String getStudentId() {
            return studentId;
        }

        public void setStudentId(String studentId) {
            this.studentId = studentId;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }

        public String getDormId() {
            return dormId;
        }

        public void setDormId(String dormId) {
            this.dormId = dormId;
        }

        public Integer getFloorNumber() {
            return floorNumber;
        }

        public void setFloorNumber(Integer floorNumber) {
            this.floorNumber = floorNumber;
        }

        public java.math.BigDecimal getPrice() {
            return price;
        }

        public void setPrice(java.math.BigDecimal price) {
            this.price = price;
        }

        public String getBuildingNumber() {
            return buildingNumber;
        }

        public void setBuildingNumber(String buildingNumber) {
            this.buildingNumber = buildingNumber;
        }

        public LocalDate getCheckInDate() {
            return checkInDate;
        }

        public void setCheckInDate(LocalDate checkInDate) {
            this.checkInDate = checkInDate;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }
    }

    public static class DormitoryAccommodationDetail {
        private String dormId;
        private Integer floorNumber;
        private Integer bedCount;
        private java.math.BigDecimal price;
        private String buildingNumber;
        private String studentId;
        private String studentName;
        private String gender;
        private String department;
        private String grade;
        private LocalDate checkInDate;
        private String paymentStatus;

        // Getters and Setters
        public String getDormId() {
            return dormId;
        }

        public void setDormId(String dormId) {
            this.dormId = dormId;
        }

        public Integer getFloorNumber() {
            return floorNumber;
        }

        public void setFloorNumber(Integer floorNumber) {
            this.floorNumber = floorNumber;
        }

        public Integer getBedCount() {
            return bedCount;
        }

        public void setBedCount(Integer bedCount) {
            this.bedCount = bedCount;
        }

        public java.math.BigDecimal getPrice() {
            return price;
        }

        public void setPrice(java.math.BigDecimal price) {
            this.price = price;
        }

        public String getBuildingNumber() {
            return buildingNumber;
        }

        public void setBuildingNumber(String buildingNumber) {
            this.buildingNumber = buildingNumber;
        }

        public String getStudentId() {
            return studentId;
        }

        public void setStudentId(String studentId) {
            this.studentId = studentId;
        }

        public String getStudentName() {
            return studentName;
        }

        public void setStudentName(String studentName) {
            this.studentName = studentName;
        }

        public String getGender() {
            return gender;
        }

        public void setGender(String gender) {
            this.gender = gender;
        }

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public String getGrade() {
            return grade;
        }

        public void setGrade(String grade) {
            this.grade = grade;
        }

        public LocalDate getCheckInDate() {
            return checkInDate;
        }

        public void setCheckInDate(LocalDate checkInDate) {
            this.checkInDate = checkInDate;
        }

        public String getPaymentStatus() {
            return paymentStatus;
        }

        public void setPaymentStatus(String paymentStatus) {
            this.paymentStatus = paymentStatus;
        }
    }
    
    /**
     * 获取所有住宿详情记录
     *
     * @return 住宿详情列表
     */
    public List<AccommodationDetail> findAllAccommodationDetails() {
        String sql = "SELECT a.id, a.dorm_id, a.student_id, a.check_in_date, a.check_out_date, a.payment_status, " +
                "s.name as student_name, s.gender, s.department, s.grade " +
                "FROM accommodation a " +
                "JOIN student s ON a.student_id = s.student_id " +
                "WHERE a.check_out_date IS NULL";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            AccommodationDetail detail = new AccommodationDetail();
            detail.setId(rs.getLong("id"));
            detail.setDormId(rs.getString("dorm_id"));
            detail.setStudentId(rs.getString("student_id"));
            detail.setCheckInDate(rs.getObject("check_in_date", LocalDate.class));
            detail.setCheckOutDate(rs.getObject("check_out_date", LocalDate.class));
            detail.setPaymentStatus(rs.getString("payment_status"));
            detail.setStudentName(rs.getString("student_name"));
            detail.setGender(rs.getString("gender"));
            detail.setDepartment(rs.getString("department"));
            detail.setGrade(rs.getString("grade"));
            return detail;
        });
    }
}