package com.dorm.repository;

import com.dorm.model.EntryExit;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public class EntryExitRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有出入记录
     *
     * @return 出入记录列表
     */
    public List<EntryExit> findAll() {
        String sql = "SELECT id, student_id, entry_type, record_time, recorder FROM entry_exit";
        return jdbcTemplate.query(sql, new EntryExitRowMapper());
    }

    /**
     * 根据ID查找出入记录
     *
     * @param id 记录ID
     * @return 出入记录
     */
    public EntryExit findById(Long id) {
        String sql = "SELECT id, student_id, entry_type, record_time, recorder FROM entry_exit WHERE id = ?";
        List<EntryExit> entries = jdbcTemplate.query(sql, new EntryExitRowMapper(), id);
        return entries.isEmpty() ? null : entries.get(0);
    }

    /**
     * 根据学生ID查找出入记录
     *
     * @param studentId 学号
     * @return 出入记录列表
     */
    public List<EntryExit> findByStudentId(String studentId) {
        String sql = "SELECT id, student_id, entry_type, record_time, recorder FROM entry_exit WHERE student_id = ?";
        return jdbcTemplate.query(sql, new EntryExitRowMapper(), studentId);
    }

    /**
     * 根据时间范围查找出入记录
     *
     * @param startTime 开始时间
     * @param endTime   结束时间
     * @return 出入记录列表
     */
    public List<EntryExit> findByTimeRange(LocalDateTime startTime, LocalDateTime endTime) {
        String sql = "SELECT id, student_id, entry_type, record_time, recorder FROM entry_exit WHERE record_time BETWEEN ? AND ?";
        return jdbcTemplate.query(sql, new EntryExitRowMapper(), startTime, endTime);
    }

    /**
     * 添加出入记录
     *
     * @param entryExit 出入记录
     * @return 影响行数
     */
    public int save(EntryExit entryExit) {
        String sql = "INSERT INTO entry_exit (student_id, entry_type, record_time, recorder) VALUES (?, ?, ?, ?)";
        return jdbcTemplate.update(sql, entryExit.getStudentId(), entryExit.getEntryType(),
                entryExit.getRecordTime(), entryExit.getRecorder());
    }

    /**
     * 更新出入记录
     *
     * @param entryExit 出入记录
     * @return 影响行数
     */
    public int update(EntryExit entryExit) {
        String sql = "UPDATE entry_exit SET student_id = ?, entry_type = ?, record_time = ?, recorder = ? WHERE id = ?";
        return jdbcTemplate.update(sql, entryExit.getStudentId(), entryExit.getEntryType(),
                entryExit.getRecordTime(), entryExit.getRecorder(), entryExit.getId());
    }

    /**
     * 删除出入记录
     *
     * @param id 记录ID
     * @return 影响行数
     */
    public int deleteById(Long id) {
        String sql = "DELETE FROM entry_exit WHERE id = ?";
        return jdbcTemplate.update(sql, id);
    }

    private static class EntryExitRowMapper implements RowMapper<EntryExit> {
        @Override
        public EntryExit mapRow(@org.springframework.lang.NonNull ResultSet rs, int rowNum) throws SQLException {
            EntryExit entryExit = new EntryExit();
            entryExit.setId(rs.getLong("id"));
            entryExit.setStudentId(rs.getString("student_id"));
            entryExit.setEntryType(rs.getString("entry_type"));
            entryExit.setRecordTime(rs.getObject("record_time", LocalDateTime.class));
            entryExit.setRecorder(rs.getString("recorder"));
            return entryExit;
        }
    }
}