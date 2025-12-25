package com.dorm.model;

import java.time.LocalDateTime;

public class EntryExit {
    private Long id;               // 记录ID
    private String studentId;      // 学号
    private String entryType;      // 出入类型
    private LocalDateTime recordTime; // 登记时间
    private String recorder;       // 登记人

    // 构造函数
    public EntryExit() {}

    public EntryExit(Long id, String studentId, String entryType, LocalDateTime recordTime, String recorder) {
        this.id = id;
        this.studentId = studentId;
        this.entryType = entryType;
        this.recordTime = recordTime;
        this.recorder = recorder;
    }

    // Getter和Setter方法
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getEntryType() {
        return entryType;
    }

    public void setEntryType(String entryType) {
        this.entryType = entryType;
    }

    public LocalDateTime getRecordTime() {
        return recordTime;
    }

    public void setRecordTime(LocalDateTime recordTime) {
        this.recordTime = recordTime;
    }

    public String getRecorder() {
        return recorder;
    }

    public void setRecorder(String recorder) {
        this.recorder = recorder;
    }

    @Override
    public String toString() {
        return "EntryExit{" +
                "id=" + id +
                ", studentId='" + studentId + '\'' +
                ", entryType='" + entryType + '\'' +
                ", recordTime=" + recordTime +
                ", recorder='" + recorder + '\'' +
                '}';
    }
}