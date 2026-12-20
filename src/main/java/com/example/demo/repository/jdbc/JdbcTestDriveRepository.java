package com.example.demo.repository.jdbc;

import com.example.demo.model.TestDrive;
import com.example.demo.model.TestDriveStatus;
import com.example.demo.repository.TestDriveRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcTestDriveRepository implements TestDriveRepository {

    private static final String SELECT_FULL = """
            SELECT t.*, d.full_name, d.phone, c.brand, c.model, c.release_year
            FROM test_drive t
            JOIN driver d ON d.id = t.driver_id
            JOIN car c    ON c.id = t.car_id
            """;

    private static final RowMapper<TestDrive> ROW_MAPPER = (rs, rowNum) -> {
        TestDrive td = new TestDrive(
                rs.getInt("id"),
                rs.getInt("driver_id"),
                rs.getInt("car_id"),
                rs.getDate("drive_date").toLocalDate(),
                TestDriveStatus.valueOf(rs.getString("status")));
        td.setDriverName(rs.getString("full_name"));
        td.setDriverPhone(rs.getString("phone"));
        td.setCarTitle(rs.getString("brand") + " " + rs.getString("model") + " (" + rs.getInt("release_year") + ")");
        return td;
    };

    private final JdbcTemplate jdbc;

    public JdbcTestDriveRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<TestDrive> findAll() {
        return jdbc.query(SELECT_FULL + " ORDER BY t.drive_date DESC, t.id DESC", ROW_MAPPER);
    }

    @Override
    public List<TestDrive> findByDriverPhone(String phone) {
        return jdbc.query(SELECT_FULL + " WHERE d.phone = ? ORDER BY t.drive_date DESC", ROW_MAPPER, phone);
    }

    @Override
    public Optional<TestDrive> findById(int id) {
        return jdbc.query(SELECT_FULL + " WHERE t.id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public boolean existsActive(int driverId, int carId, LocalDate date) {
        Integer count = jdbc.queryForObject("""
                        SELECT COUNT(*) FROM test_drive
                        WHERE driver_id = ? AND car_id = ? AND drive_date = ?
                          AND status IN ('PENDING', 'APPROVED')
                        """,
                Integer.class, driverId, carId, Date.valueOf(date));
        return count != null && count > 0;
    }

    @Override
    public int countByStatus(TestDriveStatus status) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM test_drive WHERE status = ?",
                Integer.class, status.name());
        return count == null ? 0 : count;
    }

    @Override
    public TestDrive save(TestDrive td) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(
                    "INSERT INTO test_drive (driver_id, car_id, drive_date, status) VALUES (?, ?, ?, ?)",
                    new String[]{"id"});
            ps.setInt(1, td.getDriverId());
            ps.setInt(2, td.getCarId());
            ps.setDate(3, Date.valueOf(td.getDriveDate()));
            ps.setString(4, td.getStatus().name());
            return ps;
        }, keyHolder);
        td.setId(keyHolder.getKey().intValue());
        return td;
    }

    @Override
    public void updateStatus(int id, TestDriveStatus status) {
        jdbc.update("UPDATE test_drive SET status = ? WHERE id = ?", status.name(), id);
    }
}
