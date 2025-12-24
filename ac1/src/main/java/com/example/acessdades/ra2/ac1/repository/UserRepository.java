package com.example.acessdades.ra2.ac1.repository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import com.example.acessdades.ra2.ac1.logging.CustomLogging;
import com.example.acessdades.ra2.ac1.model.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;
    
    @Autowired
    private CustomLogging customLogging;

    private static final class UserRowMapper implements RowMapper<User> {
        @Override
        public User mapRow(ResultSet rs, int rowNum) throws SQLException {
            User user = new User();
            user.setId(rs.getLong("id"));
            user.setName(rs.getString("name"));
            user.setDescription(rs.getString("description"));
            user.setEmail(rs.getString("email"));
            user.setPassword(rs.getString("password"));
            user.setUltimAcces(rs.getTimestamp("ultimAcces"));
            user.setDataCreated(rs.getTimestamp("dataCreated"));
            user.setDataUpdated(rs.getTimestamp("dataUpdated"));
            user.setImage_path(rs.getString("image_path"));
            return user;
        }
    }

    public int insertUser(User user) {
        customLogging.logInfo(
            "UserRepository", 
            "insertUser", 
            "Executant INSERT: INSERT INTO users (name, description, email, password, dataCreated, dataUpdated, image_path) VALUES (?, ?, ?, ?, ?, ?, ?)"
        );
        
        try {
            String sql = "INSERT INTO users (name, description, email, password, dataCreated, dataUpdated, image_path) VALUES (?, ?, ?, ?, ?, ?, ?)";
            int result = jdbcTemplate.update(sql,
                    user.getName(),
                    user.getDescription(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getDataCreated(),
                    user.getDataUpdated(),
                    user.getImage_path());
            
            customLogging.logInfo(
                "UserRepository", 
                "insertUser", 
                "INSERT executat correctament. Usuari creat amb ID: " + (user.getId() != null ? user.getId() : "nou")
            );
            
            return result;
        } catch (Exception e) {
            customLogging.logError(
                "UserRepository", 
                "insertUser", 
                "Error executant INSERT a la taula users", 
                e
            );
            throw e;
        }
    }

    public List<User> getAllUsers() {
        customLogging.logInfo(
            "UserRepository", 
            "getAllUsers", 
            "Executant consulta: SELECT * FROM users ORDER BY id"
        );
        
        try {
            String sql = "SELECT * FROM users ORDER BY id";
            List<User> users = jdbcTemplate.query(sql, new UserRowMapper());
            
            customLogging.logInfo(
                "UserRepository", 
                "getAllUsers", 
                "Consulta SELECT * FROM users ORDER BY id executada correctament. S'han trobat " + users.size() + " usuaris"
            );
            
            return users;
        } catch (Exception e) {
            customLogging.logError(
                "UserRepository", 
                "getAllUsers", 
                "Error executant consulta SELECT * FROM users ORDER BY id", 
                e
            );
            throw e;
        }
    }

    public User getUserById(long userId) {
        customLogging.logInfo(
            "UserRepository", 
            "getUserById", 
            "Executant consulta: SELECT * FROM users WHERE id = " + userId
        );
        
        try {
            String sql = "SELECT * FROM users WHERE id = ?";
            List<User> users = jdbcTemplate.query(sql, new UserRowMapper(), userId);
            
            User result = users.isEmpty() ? null : users.get(0);
            
            customLogging.logInfo(
                "UserRepository", 
                "getUserById", 
                "Consulta SELECT * FROM users WHERE id = " + userId + " executada correctament. Resultat: " + (result != null ? "trobat" : "no trobat")
            );
            
            return result;
        } catch (Exception e) {
            customLogging.logError(
                "UserRepository", 
                "getUserById", 
                "Error executant consulta SELECT * FROM users WHERE id = " + userId, 
                e
            );
            throw e;
        }
    }

    public int updateUser(long userId, User user) {
        customLogging.logInfo(
            "UserRepository", 
            "updateUser", 
            "Executant UPDATE: UPDATE users SET name = '" + user.getName() + "', description = '" + user.getDescription() + "', email = '" + user.getEmail() + "' WHERE id = " + userId
        );
        
        try {
            String sql = "UPDATE users SET name = ?, description = ?, email = ?, password = ?, " +
                        "dataUpdated = ?, image_path = ? WHERE id = ?";
            int result = jdbcTemplate.update(sql,
                    user.getName(),
                    user.getDescription(),
                    user.getEmail(),
                    user.getPassword(),
                    user.getDataUpdated(),
                    user.getImage_path(),
                    userId);
            
            customLogging.logInfo(
                "UserRepository", 
                "updateUser", 
                "UPDATE executat correctament per l'usuari amb ID: " + userId + ". Files afectades: " + result
            );
            
            return result;
        } catch (Exception e) {
            customLogging.logError(
                "UserRepository", 
                "updateUser", 
                "Error executant UPDATE a la taula users per l'ID: " + userId, 
                e
            );
            throw e;
        }
    }

    public int updateUserName(long userId, String name) {
        customLogging.logInfo(
            "UserRepository", 
            "updateUserName", 
            "Executant UPDATE: UPDATE users SET name = '" + name + "' WHERE id = " + userId
        );
        
        try {
            String sql = "UPDATE users SET name = ?, dataUpdated = ? WHERE id = ?";
            int result = jdbcTemplate.update(sql, 
                    name, 
                    new Timestamp(System.currentTimeMillis()), 
                    userId);
            
            customLogging.logInfo(
                "UserRepository", 
                "updateUserName", 
                "UPDATE executat correctament per l'usuari amb ID: " + userId + ". Nom canviat a: " + name + ". Files afectades: " + result
            );
            
            return result;
        } catch (Exception e) {
            customLogging.logError(
                "UserRepository", 
                "updateUserName", 
                "Error executant UPDATE a la taula users per l'ID: " + userId, 
                e
            );
            throw e;
        }
    }

    public int deleteUser(long userId) {
        customLogging.logInfo(
            "UserRepository", 
            "deleteUser", 
            "Executant DELETE: DELETE FROM users WHERE id = " + userId
        );
        
        try {
            String sql = "DELETE FROM users WHERE id = ?";
            int result = jdbcTemplate.update(sql, userId);
            
            customLogging.logInfo(
                "UserRepository", 
                "deleteUser", 
                "DELETE executat correctament per l'usuari amb ID: " + userId + ". Files afectades: " + result
            );
            
            return result;
        } catch (Exception e) {
            customLogging.logError(
                "UserRepository", 
                "deleteUser", 
                "Error executant DELETE a la taula users per l'ID: " + userId, 
                e
            );
            throw e;
        }
    }

    public int updateImagePath(long userId, String imagePath) {
        customLogging.logInfo(
            "UserRepository", 
            "updateImagePath", 
            "Executant UPDATE image_path: UPDATE users SET image_path = '" + imagePath + "' WHERE id = " + userId
        );
        
        try {
            String sql = "UPDATE users SET image_path = ?, dataUpdated = ? WHERE id = ?";
            int result = jdbcTemplate.update(sql, 
                    imagePath, 
                    new Timestamp(System.currentTimeMillis()), 
                    userId);
            
            customLogging.logInfo(
                "UserRepository", 
                "updateImagePath", 
                "UPDATE image_path executat correctament per l'usuari amb ID: " + userId + ". Nou path: " + imagePath + ". Files afectades: " + result
            );
            
            return result;
        } catch (Exception e) {
            customLogging.logError(
                "UserRepository", 
                "updateImagePath", 
                "Error executant UPDATE image_path a la taula users per l'ID: " + userId, 
                e
            );
            throw e;
        }
    }
}