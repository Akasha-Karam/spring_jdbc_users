package com.example.acessdades.ra2.ac1.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import com.example.acessdades.ra2.ac1.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private static final class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setName(rs.getString("name"));
            user.setDescription(rs.getString("description"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password"));
            user.setUltimAcces(rs.getTimestamp("ultimAcces"));  // Cambiado: sin guión bajo
            user.setDataCreated(rs.getTimestamp("dataCreated"));  // Cambiado: sin guión bajo
            user.setDataUpdated(rs.getTimestamp("dataUpdated"));  // Cambiado: sin guión bajo
            user.setImage_path(rs.getString("image_path"));
            return user;
        }
    }

    public int insertUser(User user) {
        String sql = "INSERT INTO users (name, description, email, password, dataCreated, dataUpdated, image_path) VALUES (?, ?, ?, ?, ?, ?, ?)";  // Cambiado
        return jdbcTemplate.update(sql,
                user.getName(),
                user.getDescription(),
                user.getEmail(),
                user.getPassword(),
                user.getDataCreated(),
                user.getDataUpdated(),
                user.getImage_path());
    }

    public List<User> getAllUsers() {
        String selectSql = "SELECT * FROM users ORDER BY id";
        return jdbcTemplate.query(selectSql, new UserRowMapper());
    }

    public User getUserById(long userId) {
        String selectSql = "SELECT * FROM users WHERE id = ?";
        List<User> users = jdbcTemplate.query(selectSql, new UserRowMapper(), userId);
        
        return users.isEmpty() ? null : users.get(0);
    }

    public int updateUser(long userId, User user) {
        String sql = "UPDATE users SET name = ?, description = ?, email = ?, password = ?, " +
                    "dataUpdated = ?, image_path = ? WHERE id = ?";  // Cambiado
        return jdbcTemplate.update(sql,
                user.getName(),
                user.getDescription(),
                user.getEmail(),
                user.getPassword(),
                user.getDataUpdated(),
                user.getImage_path(),
                userId);
    }

    public int updateUserName(long userId, String name) {
        String sql = "UPDATE users SET name = ?, dataUpdated = ? WHERE id = ?";  // Cambiado
        return jdbcTemplate.update(sql, 
                name, 
                new Timestamp(System.currentTimeMillis()), 
                userId);
    }

    public int deleteUser(long userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        return jdbcTemplate.update(sql, userId);
    }

    public int updateImagePath(long userId, String imagePath) {
        String sql = "UPDATE users SET image_path = ?, dataUpdated = ? WHERE id = ?";  // Cambiado
        return jdbcTemplate.update(sql, 
                imagePath, 
                new Timestamp(System.currentTimeMillis()), 
                userId);
    }
}