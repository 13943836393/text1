package com.dorm.model;

import java.time.LocalDate;

public class Accommodation {
    private Long id;              // 住宿记录ID
    private String dormId;        // 宿舍编号
    private String studentId;     // 学号
    private LocalDate checkInDate; // 入住日期
    private LocalDate checkOutDate;// 退宿日期
    private String paymentStatus;  // 缴费状态

    // 构造函数
    public Accommodation() {}

    public Accommodation(Long id, String dormId, String studentId, LocalDate checkInDate, LocalDate checkOutDate, String paymentStatus) {
        this.id = id;
        this.dormId = dormId;
        this.studentId = studentId;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        this.paymentStatus = paymentStatus;
    }

    // Getter和Setter方法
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

    @Override
    public String toString() {
        return "Accommodation{" +
                "id=" + id +
                ", dormId='" + dormId + '\'' +
                ", studentId='" + studentId + '\'' +
                ", checkInDate=" + checkInDate +
                ", checkOutDate=" + checkOutDate +
                ", paymentStatus='" + paymentStatus + '\'' +
                '}';
    }
}