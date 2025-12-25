package com.dorm.model;

import java.math.BigDecimal;

public class Dormitory {
    private String dormId;          // 宿舍编号
    private Integer floorNumber;    // 楼层
    private Integer bedCount;       // 床位数
    private BigDecimal price;       // 单价
    private String buildingNumber;  // 楼栋号
    private String remark;          // 备注

    // 构造函数
    public Dormitory() {}

    public Dormitory(String dormId, Integer floorNumber, Integer bedCount, BigDecimal price, String buildingNumber, String remark) {
        this.dormId = dormId;
        this.floorNumber = floorNumber;
        this.bedCount = bedCount;
        this.price = price;
        this.buildingNumber = buildingNumber;
        this.remark = remark;
    }

    // Getter和Setter方法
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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getBuildingNumber() {
        return buildingNumber;
    }

    public void setBuildingNumber(String buildingNumber) {
        this.buildingNumber = buildingNumber;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    @Override
    public String toString() {
        return "Dormitory{" +
                "dormId='" + dormId + '\'' +
                ", floorNumber=" + floorNumber +
                ", bedCount=" + bedCount +
                ", price=" + price +
                ", buildingNumber='" + buildingNumber + '\'' +
                ", remark='" + remark + '\'' +
                '}';
    }
}