package com.dorm.repository;

import com.dorm.model.Dormitory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Repository
public class DormitoryRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    /**
     * 获取所有宿舍信息
     *
     * @return 宿舍列表
     */
    public List<Dormitory> findAll() {
        String sql = "SELECT dorm_id, floor_number, bed_count, price, building_number, remark FROM dormitory";
        return jdbcTemplate.query(sql, new DormitoryRowMapper());
    }

    /**
     * 根据宿舍ID查找宿舍
     *
     * @param dormId 宿舍ID
     * @return 宿舍信息
     */
    public Dormitory findById(String dormId) {
        String sql = "SELECT dorm_id, floor_number, bed_count, price, building_number, remark FROM dormitory WHERE dorm_id = ?";
        List<Dormitory> dormitories = jdbcTemplate.query(sql, new DormitoryRowMapper(), dormId);
        return dormitories.isEmpty() ? null : dormitories.get(0);
    }

    /**
     * 根据楼栋号查找宿舍
     *
     * @param buildingNumber 楼栋号
     * @return 宿舍列表
     */
    public List<Dormitory> findByBuildingNumber(String buildingNumber) {
        String sql = "SELECT dorm_id, floor_number, bed_count, price, building_number, remark FROM dormitory WHERE building_number = ?";
        return jdbcTemplate.query(sql, new DormitoryRowMapper(), buildingNumber);
    }

    /**
     * 添加宿舍
     *
     * @param dormitory 宿舍信息
     * @return 影响行数
     */
    public int save(Dormitory dormitory) {
        String sql = "INSERT INTO dormitory (dorm_id, floor_number, bed_count, price, building_number, remark) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbcTemplate.update(sql, dormitory.getDormId(), dormitory.getFloorNumber(), dormitory.getBedCount(),
                dormitory.getPrice(), dormitory.getBuildingNumber(), dormitory.getRemark());
    }

    /**
     * 更新宿舍信息
     *
     * @param dormitory 宿舍信息
     * @return 影响行数
     */
    public int update(Dormitory dormitory) {
        String sql = "UPDATE dormitory SET floor_number = ?, bed_count = ?, price = ?, building_number = ?, remark = ? WHERE dorm_id = ?";
        return jdbcTemplate.update(sql, 
                dormitory.getFloorNumber(), 
                dormitory.getBedCount(), 
                dormitory.getPrice(),
                dormitory.getBuildingNumber(), 
                dormitory.getRemark(), 
                dormitory.getDormId());
    }

    /**
     * 删除宿舍
     *
     * @param dormId 宿舍ID
     * @return 影响行数
     */
    public int deleteById(String dormId) {
        String sql = "DELETE FROM dormitory WHERE dorm_id = ?";
        return jdbcTemplate.update(sql, dormId);
    }

    /**
     * 统计各楼栋宿舍情况
     *
     * @return 楼栋宿舍统计信息
     */
    public List<DormitoryStats> getDormitoryStats() {
        String sql = "SELECT d.building_number, " +
                "COUNT(*) as total_dorms, " +
                "SUM(CASE WHEN occ.current_occupancy >= d.bed_count THEN 1 ELSE 0 END) as full_dorms, " +
                "SUM(CASE WHEN occ.current_occupancy IS NULL OR occ.current_occupancy < d.bed_count THEN 1 ELSE 0 END) as vacant_dorms " +
                "FROM dormitory d " +
                "LEFT JOIN (SELECT dorm_id, COUNT(*) as current_occupancy FROM accommodation WHERE check_out_date IS NULL GROUP BY dorm_id) occ " +
                "ON d.dorm_id = occ.dorm_id " +
                "GROUP BY d.building_number";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            DormitoryStats stats = new DormitoryStats();
            stats.setBuildingNumber(rs.getString("building_number"));
            stats.setTotalDorms(rs.getInt("total_dorms"));
            stats.setFullDorms(rs.getInt("full_dorms"));
            stats.setVacantDorms(rs.getInt("vacant_dorms"));
            return stats;
        });
    }

    /**
     * 获取宿舍当前入住人数
     *
     * @param dormId 宿舍ID
     * @return 当前入住人数
     */
    public Integer getCurrentOccupancy(String dormId) {
        String sql = "SELECT COUNT(*) FROM accommodation WHERE dorm_id = ? AND check_out_date IS NULL";
        return jdbcTemplate.queryForObject(sql, Integer.class, dormId);
    }

    /**
     * 查找可用宿舍（床位未用尽）
     *
     * @param department 院系
     * @param grade      年级
     * @return 可用宿舍列表
     */
    public List<Dormitory> findAvailableDormitories(String department, String grade) {
        String sql = "SELECT d.dorm_id, d.floor_number, d.bed_count, d.price, d.building_number, d.remark " +
                "FROM dormitory d " +
                "LEFT JOIN (SELECT dorm_id, COUNT(*) as current_occupancy FROM accommodation WHERE check_out_date IS NULL GROUP BY dorm_id) occ " +
                "ON d.dorm_id = occ.dorm_id " +
                "WHERE (occ.current_occupancy < d.bed_count OR occ.current_occupancy IS NULL)";

        return jdbcTemplate.query(sql, new DormitoryRowMapper());
    }

    private static class DormitoryRowMapper implements RowMapper<Dormitory> {
        @Override
        public Dormitory mapRow(@NonNull ResultSet rs, int rowNum) throws SQLException {
            Dormitory dormitory = new Dormitory();
            dormitory.setDormId(rs.getString("dorm_id"));
            dormitory.setFloorNumber(rs.getInt("floor_number"));
            dormitory.setBedCount(rs.getInt("bed_count"));
            dormitory.setPrice(rs.getBigDecimal("price"));
            dormitory.setBuildingNumber(rs.getString("building_number"));
            dormitory.setRemark(rs.getString("remark"));
            return dormitory;
        }
    }

    public static class DormitoryStats {
        private String buildingNumber;
        private int totalDorms;
        private int fullDorms;
        private int vacantDorms;

        public String getBuildingNumber() {
            return buildingNumber;
        }

        public void setBuildingNumber(String buildingNumber) {
            this.buildingNumber = buildingNumber;
        }

        public int getTotalDorms() {
            return totalDorms;
        }

        public void setTotalDorms(int totalDorms) {
            this.totalDorms = totalDorms;
        }

        public int getFullDorms() {
            return fullDorms;
        }

        public void setFullDorms(int fullDorms) {
            this.fullDorms = fullDorms;
        }

        public int getVacantDorms() {
            return vacantDorms;
        }

        public void setVacantDorms(int vacantDorms) {
            this.vacantDorms = vacantDorms;
        }
    }
}