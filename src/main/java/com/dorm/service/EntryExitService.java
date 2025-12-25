package com.dorm.service;

import com.dorm.model.EntryExit;
import com.dorm.repository.EntryExitRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EntryExitService {

    @Autowired
    private EntryExitRepository entryExitRepository;

    /**
     * 获取所有出入记录
     *
     * @return 出入记录列表
     */
    public List<EntryExit> getAllEntries() {
        return entryExitRepository.findAll();
    }

    /**
     * 根据ID查找出入记录
     *
     * @param id 记录ID
     * @return 出入记录
     */
    public EntryExit getEntryById(Long id) {
        return entryExitRepository.findById(id);
    }

    /**
     * 根据学生ID查找出入记录
     *
     * @param studentId 学号
     * @return 出入记录列表
     */
    public List<EntryExit> getEntriesByStudentId(String studentId) {
        return entryExitRepository.findByStudentId(studentId);
    }

    /**
     * 根据时间范围查找出入记录
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 出入记录列表
     */
    public List<EntryExit> getEntriesByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        return entryExitRepository.findByTimeRange(startTime, endTime);
    }

    /**
     * 添加出入记录
     *
     * @param entryExit 出入记录
     * @return 是否成功
     */
    public boolean addEntry(EntryExit entryExit) {
        try {
            return entryExitRepository.save(entryExit) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 更新出入记录
     *
     * @param entryExit 出入记录
     * @return 是否成功
     */
    public boolean updateEntry(EntryExit entryExit) {
        try {
            return entryExitRepository.update(entryExit) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 删除出入记录
     *
     * @param id 记录ID
     * @return 是否成功
     */
    public boolean deleteEntry(Long id) {
        try {
            return entryExitRepository.deleteById(id) > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}