package com.example.demo.repository.jdbc;

import com.example.demo.model.Driver;
import com.example.demo.repository.DriverRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcDriverRepository implements DriverRepository {

    private static final RowMapper<Driver> ROW_MAPPER = (rs, rowNum) -> new Driver(
            rs.getInt("id"),
            rs.getString("full_name"),
            rs.getString("phone"),
            rs.getString("license_number"));

    private final JdbcTemplate jdbc;

    public JdbcDriverRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Driver> findAll() {
        return jdbc.query("SELECT * FROM driver ORDER BY full_name", ROW_MAPPER);
    }

    @Override
    public Optional<Driver> findById(int id) {
        return jdbc.query("SELECT * FROM driver WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public Optional<Driver> findByLicenseNumber(String licenseNumber) {
        return jdbc.query("SELECT * FROM driver WHERE UPPER(license_number) = UPPER(?)", ROW_MAPPER, licenseNumber)
                .stream().findFirst();
    }

    @Override
    public Driver save(Driver driver) {
        if (driver.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO driver (full_name, phone, license_number) VALUES (?, ?, ?)",
                        new String[]{"id"});
                ps.setString(1, driver.getFullName());
                ps.setString(2, driver.getPhone());
                ps.setString(3, driver.getLicenseNumber());
                return ps;
            }, keyHolder);
            driver.setId(keyHolder.getKey().intValue());
        } else {
            jdbc.update("UPDATE driver SET full_name = ?, phone = ?, license_number = ? WHERE id = ?",
                    driver.getFullName(), driver.getPhone(), driver.getLicenseNumber(), driver.getId());
        }
        return driver;
    }

    @Override
    public void deleteById(int id) {
        jdbc.update("DELETE FROM driver WHERE id = ?", id);
    }
}
