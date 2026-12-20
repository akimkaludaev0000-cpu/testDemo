package com.example.demo.repository.jdbc;

import com.example.demo.model.Car;
import com.example.demo.repository.CarRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcCarRepository implements CarRepository {

    private static final String SELECT_WITH_SHOWROOM = """
            SELECT c.*, s.name AS showroom_name
            FROM car c
            JOIN showroom s ON s.id = c.showroom_id
            """;

    private static final RowMapper<Car> ROW_MAPPER = (rs, rowNum) -> {
        Car car = new Car(
                rs.getInt("id"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getInt("release_year"),
                rs.getInt("price"),
                rs.getInt("horsepower"),
                rs.getBoolean("available"),
                rs.getInt("showroom_id"));
        car.setShowroomName(rs.getString("showroom_name"));
        return car;
    };

    private final JdbcTemplate jdbc;

    public JdbcCarRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Car> findAll() {
        return jdbc.query(SELECT_WITH_SHOWROOM + " ORDER BY c.brand, c.model", ROW_MAPPER);
    }

    @Override
    public List<Car> findAvailable(Integer showroomId) {
        if (showroomId == null) {
            return jdbc.query(SELECT_WITH_SHOWROOM + " WHERE c.available = TRUE ORDER BY c.brand, c.model",
                    ROW_MAPPER);
        }
        return jdbc.query(SELECT_WITH_SHOWROOM
                        + " WHERE c.available = TRUE AND c.showroom_id = ? ORDER BY c.brand, c.model",
                ROW_MAPPER, showroomId);
    }

    @Override
    public Optional<Car> findById(int id) {
        return jdbc.query(SELECT_WITH_SHOWROOM + " WHERE c.id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public int countByShowroomId(int showroomId) {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM car WHERE showroom_id = ?",
                Integer.class, showroomId);
        return count == null ? 0 : count;
    }

    @Override
    public Car save(Car car) {
        if (car.isNew()) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement("""
                        INSERT INTO car (brand, model, release_year, price, horsepower, available, showroom_id)
                        VALUES (?, ?, ?, ?, ?, ?, ?)
                        """, new String[]{"id"});
                ps.setString(1, car.getBrand());
                ps.setString(2, car.getModel());
                ps.setInt(3, car.getReleaseYear());
                ps.setInt(4, car.getPrice());
                ps.setInt(5, car.getHorsepower());
                ps.setBoolean(6, car.isAvailable());
                ps.setInt(7, car.getShowroomId());
                return ps;
            }, keyHolder);
            car.setId(keyHolder.getKey().intValue());
        } else {
            jdbc.update("""
                            UPDATE car SET brand = ?, model = ?, release_year = ?, price = ?,
                                           horsepower = ?, available = ?, showroom_id = ?
                            WHERE id = ?
                            """,
                    car.getBrand(), car.getModel(), car.getReleaseYear(), car.getPrice(),
                    car.getHorsepower(), car.isAvailable(), car.getShowroomId(), car.getId());
        }
        return car;
    }

    @Override
    public void deleteById(int id) {
        jdbc.update("DELETE FROM car WHERE id = ?", id);
    }
}
