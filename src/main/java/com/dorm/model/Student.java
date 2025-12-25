package com.dorm.model;

public class Student {
    private String studentId;    // 学号
    private String name;         // 姓名
    private String gender;       // 性别
    private Integer age;         // 年龄
    private String department;   // 所在院系
    private String grade;        // 年级
    private String phone;        // 电话
    private String remark;       // 备注

    // 构造函数
    public Student() {}

    public Student(String studentId, String name, String gender, Integer age, String department, String grade, String phone, String remark) {
        this.studentId = studentId;
        this.name = name;
        this.gender = gender;
        this.age = age;
        this.department = department;
        this.grade = grade;
        this.phone = phone;
        this.remark = remark;
    }

    // Getter和Setter方法
    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public Integer getAge() {
        return age;
    }

    public void setAge(Integer age) {
        this.age = age;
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", gender='" + gender + '\'' +
                ", age=" + age +
                ", department='" + department + '\'' +
                ", grade='" + grade + '\'' +
                ", phone='" + phone + '\'' +
                ", remark='" + remark + '\'' +
                '}';
    }
}