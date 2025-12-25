package com.dorm.repository;

import com.dorm.model.Student;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import org.springframework.lang.NonNull;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@Repository
public class StudentRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有学生信息
     *
     * @return 学生列表
     */
    public List<Student> findAll() {
        String sql = "SELECT student_id, name, gender, age, department, grade, phone, remark FROM student";
        return jdbcTemplate.query(sql, new StudentRowMapper());
    }

    /**
     * 根据学号查找学生
     *
     * @param studentId 学号
     * @return 学生信息
     */
    public Student findById(String studentId) {
        String sql = "SELECT student_id, name, gender, age, department, grade, phone, remark FROM student WHERE student_id = ?";
        List<Student> students = jdbcTemplate.query(sql, new StudentRowMapper(), studentId);
        return students.isEmpty() ? null : students.get(0);
    }

    /**
     * 根据姓名查找学生
     *
     * @param name 学生姓名
     * @return 学生列表
     */
    public List<Student> findByName(String name) {
        String sql = "SELECT student_id, name, gender, age, department, grade, phone, remark FROM student WHERE name LIKE ?";
        return jdbcTemplate.query(sql, new StudentRowMapper(), "%" + name + "%");
    }

    /**
     * 根据院系和年级查找学生
     *
     * @param department 院系
     * @param grade      年级
     * @return 学生列表
     */
    public List<Student> findByDepartmentAndGrade(String department, String grade) {
        String sql = "SELECT student_id, name, gender, age, department, grade, phone, remark FROM student WHERE department = ? AND grade = ?";
        return jdbcTemplate.query(sql, new StudentRowMapper(), department, grade);
    }

    /**
     * 根据姓名、院系和年级查找学生（支持任意组合条件）
     *
     * @param name       学生姓名（可为空）
     * @param department 院系（可为空）
     * @param grade      年级（可为空）
     * @return 学生列表
     */
    @NonNull
    @SuppressWarnings("null")
    public List<Student> getStudentsWithConditions(String name, String department, String grade) {
        StringBuilder sql = new StringBuilder("SELECT student_id, name, gender, age, department, grade, phone, remark FROM student WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (name != null && !name.isEmpty()) {
            sql.append(" AND name LIKE ?");
            params.add("%" + name + "%");
        }

        if (department != null && !department.isEmpty()) {
            sql.append(" AND department = ?");
            params.add(department);
        }

        if (grade != null && !grade.isEmpty()) {
            sql.append(" AND grade = ?");
            params.add(grade);
        }

        String sqlString = sql.toString();
        return jdbcTemplate.query(sqlString, new StudentRowMapper(), params.toArray());
    }

    /**
     * 添加学生
     *
     * @param student 学生信息
     * @return 影响行数
     */
    public int save(Student student) {
        String sql = "INSERT INTO student (student_id, name, gender, age, department, grade, phone, remark) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, student.getStudentId(), student.getName(), student.getGender(),
                student.getAge(), student.getDepartment(), student.getGrade(), student.getPhone(), student.getRemark());
    }

    /**
     * 更新学生信息
     *
     * @param student 学生信息
     * @return 影响行数
     */
    public int update(Student student) {
        String sql = "UPDATE student SET name = ?, gender = ?, age = ?, department = ?, grade = ?, phone = ?, remark = ? WHERE student_id = ?";
        return jdbcTemplate.update(sql, student.getName(), student.getGender(), student.getAge(),
                student.getDepartment(), student.getGrade(), student.getPhone(), student.getRemark(), student.getStudentId());
    }

    /**
     * 删除学生
     *
     * @param studentId 学号
     * @return 影响行数
     */
    public int deleteById(String studentId) {
        String sql = "DELETE FROM student WHERE student_id = ?";
        return jdbcTemplate.update(sql, studentId);
    }

    /**
     * 检查学生是否有有效的住宿记录
     *
     * @param studentId 学号
     * @return 是否有有效住宿记录
     */
    public boolean hasValidAccommodation(String studentId) {
        String sql = "SELECT COUNT(*) FROM accommodation WHERE student_id = ? AND check_out_date IS NULL";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, studentId);
        return count != null && count > 0;
    }

    /**
     * 统计各院系学生情况
     *
     * @return 院系学生统计信息
     */
    public List<DepartmentStats> getDepartmentStats() {
        String sql = "SELECT s.department, " +
                "COUNT(*) as total_students, " +
                "SUM(CASE WHEN acc.student_id IS NOT NULL THEN 1 ELSE 0 END) as accommodated_students " +
                "FROM student s " +
                "LEFT JOIN (SELECT DISTINCT student_id FROM accommodation WHERE check_out_date IS NULL) acc " +
                "ON s.student_id = acc.student_id " +
                "GROUP BY s.department";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            DepartmentStats stats = new DepartmentStats();
            stats.setDepartment(rs.getString("department"));
            stats.setTotalStudents(rs.getInt("total_students"));
            stats.setAccommodatedStudents(rs.getInt("accommodated_students"));
            return stats;
        });
    }

    /**
     * 根据院系统计各年级入住情况
     *
     * @return 年级入住统计信息
     */
    public List<GradeStats> getGradeStatsByDepartment() {
        String sql = "SELECT s.department, s.grade, " +
                "COUNT(*) as total_students, " +
                "SUM(CASE WHEN acc.student_id IS NOT NULL THEN 1 ELSE 0 END) as accommodated_students " +
                "FROM student s " +
                "LEFT JOIN (SELECT DISTINCT student_id FROM accommodation WHERE check_out_date IS NULL) acc " +
                "ON s.student_id = acc.student_id " +
                "GROUP BY s.department, s.grade " +
                "ORDER BY s.department, s.grade";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            GradeStats stats = new GradeStats();
            stats.setDepartment(rs.getString("department"));
            stats.setGrade(rs.getString("grade"));
            stats.setTotalStudents(rs.getInt("total_students"));
            stats.setAccommodatedStudents(rs.getInt("accommodated_students"));
            return stats;
        });
    }

    private static class StudentRowMapper implements RowMapper<Student> {
        @Override
        @NonNull
        public Student mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Student student = new Student();
            student.setStudentId(rs.getString("student_id"));
            student.setName(rs.getString("name"));
            student.setGender(rs.getString("gender"));
            student.setAge(rs.getInt("age"));
            student.setDepartment(rs.getString("department"));
            student.setGrade(rs.getString("grade"));
            student.setPhone(rs.getString("phone"));
            student.setRemark(rs.getString("remark"));
            return student;
        }
    }

    public static class DepartmentStats {
        private String department;
        private int totalStudents;
        private int accommodatedStudents;

        public String getDepartment() {
            return department;
        }

        public void setDepartment(String department) {
            this.department = department;
        }

        public int getTotalStudents() {
            return totalStudents;
        }

        public void setTotalStudents(int totalStudents) {
            this.totalStudents = totalStudents;
        }

        public int getAccommodatedStudents() {
            return accommodatedStudents;
        }

        public void setAccommodatedStudents(int accommodatedStudents) {
            this.accommodatedStudents = accommodatedStudents;
        }
    }

    public static class GradeStats {
        private String department;
        private String grade;
        private int totalStudents;
        private int accommodatedStudents;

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

        public int getTotalStudents() {
            return totalStudents;
        }

        public void setTotalStudents(int totalStudents) {
            this.totalStudents = totalStudents;
        }

        public int getAccommodatedStudents() {
            return accommodatedStudents;
        }

        public void setAccommodatedStudents(int accommodatedStudents) {
            this.accommodatedStudents = accommodatedStudents;
        }
    }
}