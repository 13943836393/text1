package com.dorm.service;

import com.dorm.model.Student;
import com.dorm.repository.StudentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class StudentService {

    @Autowired
    private StudentRepository studentRepository;

    /**
     * 获取所有学生信息
     *
     * @return 学生列表
     */
    public List<Student> getAllStudents() {
        return studentRepository.findAll();
    }

    /**
     * 根据学号查找学生
     *
     * @param studentId 学号
     * @return 学生信息
     */
    public Student getStudentById(String studentId) {
        return studentRepository.findById(studentId);
    }

    /**
     * 根据姓名查找学生
     *
     * @param name 学生姓名
     * @return 学生列表
     */
    public List<Student> getStudentsByName(String name) {
        return studentRepository.findByName(name);
    }

    /**
     * 根据院系和年级查找学生
     *
     * @param department 院系
     * @param grade      年级
     * @return 学生列表
     */
    public List<Student> getStudentsByDepartmentAndGrade(String department, String grade) {
        return studentRepository.findByDepartmentAndGrade(department, grade);
    }

    /**
     * 根据姓名、院系和年级条件查询学生（支持任意组合条件）
     *
     * @param name       学生姓名
     * @param department 院系
     * @param grade      年级
     * @return 学生列表
     */
    public List<Student> getStudentsWithConditions(String name, String department, String grade) {
        return studentRepository.getStudentsWithConditions(name, department, grade);
    }

    /**
     * 添加学生
     *
     * @param student 学生信息
     * @return 是否成功
     */
    public boolean addStudent(Student student) {
        try {
            return studentRepository.save(student) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 更新学生信息
     *
     * @param student 学生信息
     * @return 是否成功
     */
    public boolean updateStudent(Student student) {
        try {
            return studentRepository.update(student) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 删除学生
     *
     * @param studentId 学号
     * @return 是否成功
     */
    public boolean deleteStudent(String studentId) {
        // 检查是否有有效的住宿记录
        if (studentRepository.hasValidAccommodation(studentId)) {
            return false; // 有有效住宿记录，不能删除
        }
        
        try {
            return studentRepository.deleteById(studentId) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取院系统计数据
     *
     * @return 院系学生统计信息
     */
    public List<StudentRepository.DepartmentStats> getDepartmentStats() {
        return studentRepository.getDepartmentStats();
    }

    /**
     * 获取年级统计数据
     *
     * @return 年级学生统计信息
     */
    public List<StudentRepository.GradeStats> getGradeStatsByDepartment() {
        return studentRepository.getGradeStatsByDepartment();
    }

    /**
     * 检查学生是否有有效的住宿记录
     *
     * @param studentId 学号
     * @return 是否有有效住宿记录
     */
    public boolean hasValidAccommodation(String studentId) {
        return studentRepository.hasValidAccommodation(studentId);
    }
}