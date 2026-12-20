package com.example.demo.repository.jdbc;

import com.example.demo.model.Showroom;
import com.example.demo.repository.ShowroomRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.List;
import java.util.Optional;

@Repository
public class JdbcShowroomRepository implements ShowroomRepository {

    private static final RowMapper<Showroom> ROW_MAPPER = (rs, rowNum) -> new Showroom(
            rs.getInt("id"),
            rs.getString("name"),
            rs.getString("address"));

    private final JdbcTemplate jdbc;

    public JdbcShowroomRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public List<Showroom> findAll() {
        return jdbc.query("SELECT * FROM showroom ORDER BY name", ROW_MAPPER);
    }

    @Override
    public Optional<Showroom> findById(int id) {
        return jdbc.query("SELECT * FROM showroom WHERE id = ?", ROW_MAPPER, id).stream().findFirst();
    }

    @Override
    public boolean existsByName(String name, Integer excludeId) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM showroom WHERE LOWER(name) = LOWER(?) AND id <> ?",
                Integer.class, name, excludeId == null ? -1 : excludeId);
        return count != null && count > 0;
    }

    @Override
    public Showroom save(Showroom showroom) {
        if (showroom.isNew()) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbc.update(con -> {
                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO showroom (name, address) VALUES (?, ?)", new String[]{"id"});
                ps.setString(1, showroom.getName());
                ps.setString(2, showroom.getAddress());
                return ps;
            }, keyHolder);
            showroom.setId(keyHolder.getKey().intValue());
        } else {
            jdbc.update("UPDATE showroom SET name = ?, address = ? WHERE id = ?",
                    showroom.getName(), showroom.getAddress(), showroom.getId());
        }
        return showroom;
    }

    @Override
    public void deleteById(int id) {
        jdbc.update("DELETE FROM showroom WHERE id = ?", id);
    }
}
