package com.dorm.service;

import com.dorm.model.Accommodation;
import com.dorm.repository.AccommodationRepository;
import com.dorm.repository.DormitoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import javax.sql.DataSource;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;

@Service
public class AccommodationService {

    @Autowired
    private AccommodationRepository accommodationRepository;

    @Autowired
    private DormitoryRepository dormitoryRepository;
    
    @Autowired
    private DataSource dataSource;

    /**
     * 获取所有住宿记录
     *
     * @return 住宿记录列表
     */
    public List<Accommodation> getAllAccommodations() {
        return accommodationRepository.findAll();
    }

    /**
     * 根据ID查找住宿记录
     *
     * @param id 记录ID
     * @return 住宿记录
     */
    public Accommodation getAccommodationById(Long id) {
        return accommodationRepository.findById(id);
    }

    /**
     * 根据学生ID查找住宿记录
     *
     * @param studentId 学号
     * @return 住宿记录列表
     */
    public List<Accommodation> getAccommodationsByStudentId(String studentId) {
        return accommodationRepository.findByStudentId(studentId);
    }

    /**
     * 根据宿舍ID查找住宿记录
     *
     * @param dormId 宿舍编号
     * @return 住宿记录列表
     */
    public List<Accommodation> getAccommodationsByDormId(String dormId) {
        return accommodationRepository.findByDormId(dormId);
    }

    /**
     * 添加住宿记录（入住登记）
     *
     * @param accommodation 住宿记录
     * @return 是否成功
     */
    public String addAccommodation(Accommodation accommodation) {
        // 检查学生是否已经有有效的住宿记录
        Accommodation existingAccommodation = accommodationRepository.findValidAccommodationByStudentId(accommodation.getStudentId());
        if (existingAccommodation != null) {
            return "学生已有有效的住宿记录，请先办理退宿手续";
        }

        // 检查宿舍是否还有空床位
        Integer currentOccupancy = dormitoryRepository.getCurrentOccupancy(accommodation.getDormId());
        Integer bedCount = dormitoryRepository.findById(accommodation.getDormId()).getBedCount();
        if (currentOccupancy != null && currentOccupancy >= bedCount) {
            return "宿舍床位已满，无法安排入住";
        }

        try {
            int result = accommodationRepository.save(accommodation);
            return result > 0 ? "入住登记成功" : "入住登记失败";
        } catch (Exception e) {
            e.printStackTrace();
            return "入住登记异常：" + e.getMessage();
        }
    }

    /**
     * 更新住宿记录（换宿舍）
     *
     * @param accommodation 住宿记录
     * @return 是否成功
     */
    public String updateAccommodation(Accommodation accommodation) {
        try {
            int result = accommodationRepository.update(accommodation);
            return result > 0 ? "住宿记录更新成功" : "住宿记录更新失败";
        } catch (Exception e) {
            e.printStackTrace();
            return "住宿记录更新异常：" + e.getMessage();
        }
    }

    /**
     * 办理退宿
     *
     * @param accommodationId 住宿记录ID
     * @param checkoutDate   退宿日期
     * @return 是否成功
     */
    public String checkoutAccommodation(Long accommodationId, LocalDate checkoutDate) {
        Accommodation accommodation = accommodationRepository.findById(accommodationId);
        if (accommodation == null) {
            return "未找到对应的住宿记录";
        }

        accommodation.setCheckOutDate(checkoutDate);
        try {
            int result = accommodationRepository.update(accommodation);
            return result > 0 ? "退宿办理成功" : "退宿办理失败";
        } catch (Exception e) {
            e.printStackTrace();
            return "退宿办理异常：" + e.getMessage();
        }
    }

    /**
     * 根据宿舍编号和学号查找住宿记录
     *
     * @param dormId    宿舍编号
     * @param studentId 学号
     * @return 住宿记录
     */
    public Accommodation getAccommodationByDormIdAndStudentId(String dormId, String studentId) {
        return accommodationRepository.findByDormIdAndStudentId(dormId, studentId);
    }

    /**
     * 根据楼栋号查找住宿详情
     *
     * @param buildingNumber 楼栋号
     * @return 住宿详情列表
     */
    public List<AccommodationRepository.AccommodationDetail> getAccommodationDetailsByBuildingNumber(String buildingNumber) {
        return accommodationRepository.findDetailsByBuildingNumber(buildingNumber);
    }

    /**
     * 根据学生姓名查找住宿详情
     *
     * @param studentName 学生姓名
     * @return 住宿详情列表
     */
    public List<AccommodationRepository.StudentAccommodationDetail> getStudentAccommodationDetailsByName(String studentName) {
        return accommodationRepository.findStudentAccommodationDetailsByName(studentName);
    }

    /**
     * 根据宿舍ID查找住宿详情
     *
     * @param dormId 宿舍ID
     * @return 住宿详情列表
     */
    public List<AccommodationRepository.DormitoryAccommodationDetail> getDormitoryAccommodationDetailsById(String dormId) {
        return accommodationRepository.findDormitoryAccommodationDetailsById(dormId);
    }

    /**
     * 办理换宿舍
     *
     * @param studentId     学号
     * @param oldDormId     原宿舍ID
     * @param newDormId     新宿舍ID
     * @param checkoutDate  原宿舍退宿日期
     * @param checkinDate   新宿舍入住日期
     * @param paymentStatus 缴费状态
     * @return 操作结果
     */
    public String changeDormitory(String studentId, String oldDormId, String newDormId, 
                                  LocalDate checkoutDate, LocalDate checkinDate, String paymentStatus) {
        // 检查新宿舍是否还有空床位
        Integer currentOccupancy = dormitoryRepository.getCurrentOccupancy(newDormId);
        Integer bedCount = dormitoryRepository.findById(newDormId).getBedCount();
        if (currentOccupancy != null && currentOccupancy >= bedCount) {
            return "新宿舍床位已满，无法安排入住";
        }

        try {
            // 更新原宿舍的退宿日期
            Accommodation oldAccommodation = accommodationRepository.findByDormIdAndStudentId(oldDormId, studentId);
            if (oldAccommodation != null) {
                oldAccommodation.setCheckOutDate(checkoutDate);
                accommodationRepository.update(oldAccommodation);
            }

            // 添加新宿舍的入住记录
            Accommodation newAccommodation = new Accommodation();
            newAccommodation.setDormId(newDormId);
            newAccommodation.setStudentId(studentId);
            newAccommodation.setCheckInDate(checkinDate);
            newAccommodation.setPaymentStatus(paymentStatus);
            accommodationRepository.save(newAccommodation);

            return "换宿舍办理成功";
        } catch (Exception e) {
            e.printStackTrace();
            return "换宿舍办理异常：" + e.getMessage();
        }
    }
    
    /**
     * 获取宿舍入住人数（调用存储过程）
     * 
     * @param dormId 宿舍ID
     * @return 入住人数
     */
    public int getDormitoryOccupancy(String dormId) {
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{CALL GetDormitoryOccupancy(?, ?)}")) {
            
            callableStatement.setString(1, dormId);
            callableStatement.registerOutParameter(2, java.sql.Types.INTEGER);
            callableStatement.execute();
            
            return callableStatement.getInt(2);
        } catch (SQLException e) {
            e.printStackTrace();
            return -1; // 错误标识
        }
    }
    
    /**
     * 获取楼栋入住详情（调用存储过程）
     * 
     * @param buildingNumber 楼栋号
     * @return 入住详情结果集
     */
    public ResultSet getBuildingOccupancyDetails(String buildingNumber) {
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{CALL GetBuildingOccupancyDetails(?)}")) {
            
            callableStatement.setString(1, buildingNumber);
            return callableStatement.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 获取学生住宿历史（调用存储过程）
     * 
     * @param studentId 学生ID
     * @return 住宿历史结果集
     */
    public ResultSet getStudentAccommodationHistory(String studentId) {
        try (Connection connection = dataSource.getConnection();
             CallableStatement callableStatement = connection.prepareCall("{CALL GetStudentAccommodationHistory(?)}")) {
            
            callableStatement.setString(1, studentId);
            return callableStatement.executeQuery();
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
    
    /**
     * 获取所有住宿详情记录
     * 
     * @return 所有住宿详情列表
     */
    public List<AccommodationRepository.AccommodationDetail> getAllAccommodationsWithDetails() {
        return accommodationRepository.findAllAccommodationDetails();
    }
}