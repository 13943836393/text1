package com.dorm.service;

import com.dorm.model.Dormitory;
import com.dorm.repository.DormitoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DormitoryService {

    @Autowired
    private DormitoryRepository dormitoryRepository;

    /**
     * 获取所有宿舍信息
     *
     * @return 宿舍列表
     */
    public List<Dormitory> getAllDormitories() {
        return dormitoryRepository.findAll();
    }

    /**
     * 根据宿舍ID查找宿舍
     *
     * @param dormId 宿舍ID
     * @return 宿舍信息
     */
    public Dormitory getDormitoryById(String dormId) {
        return dormitoryRepository.findById(dormId);
    }

    /**
     * 根据楼栋号查找宿舍
     *
     * @param buildingNumber 楼栋号
     * @return 宿舍列表
     */
    public List<Dormitory> getDormitoriesByBuildingNumber(String buildingNumber) {
        return dormitoryRepository.findByBuildingNumber(buildingNumber);
    }

    /**
     * 添加宿舍
     *
     * @param dormitory 宿舍信息
     * @return 是否成功
     */
    public boolean addDormitory(Dormitory dormitory) {
        try {
            return dormitoryRepository.save(dormitory) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 更新宿舍信息
     *
     * @param dormitory 宿舍信息
     * @return 是否成功
     */
    public boolean updateDormitory(Dormitory dormitory) {
        try {
            return dormitoryRepository.update(dormitory) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 删除宿舍
     *
     * @param dormId 宿舍ID
     * @return 是否成功
     */
    public boolean deleteDormitory(String dormId) {
        try {
            return dormitoryRepository.deleteById(dormId) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 获取宿舍统计数据
     *
     * @return 楼栋宿舍统计信息
     */
    public List<DormitoryRepository.DormitoryStats> getDormitoryStats() {
        return dormitoryRepository.getDormitoryStats();
    }

    /**
     * 获取宿舍当前入住人数
     *
     * @param dormId 宿舍ID
     * @return 当前入住人数
     */
    public Integer getCurrentOccupancy(String dormId) {
        return dormitoryRepository.getCurrentOccupancy(dormId);
    }

    /**
     * 查找可用宿舍（床位未用尽）
     *
     * @param department 院系
     * @param grade      年级
     * @return 可用宿舍列表
     */
    public List<Dormitory> findAvailableDormitories(String department, String grade) {
        return dormitoryRepository.findAvailableDormitories(department, grade);
    }
}