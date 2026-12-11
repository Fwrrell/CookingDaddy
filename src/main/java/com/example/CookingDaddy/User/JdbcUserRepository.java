package com.example.CookingDaddy.User;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcUserRepository implements UserRepository {
    @Autowired
    private JdbcTemplate jdbcTemplate;

    public void store(User user) throws Exception {
        String sql = "INSERT INTO users (username, email, fullname, password, role) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.getUsername(), user.getEmail(), user.getFullname(), user.getPassword(),
                user.getRole());
    }

    public Optional<User> findByUsernameOrEmail(String identifier) {
        String sql = "SELECT * FROM users WHERE Username = ? OR Email = ?";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, identifier, identifier);
        return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<User> getAllUsers() {
        // TODO Auto-generated method stub
        String sql = "SELECT * FROM users";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser);

        if (results == null) {
            return null;
        }

        return results;
    }

    @Override
    public void addNewUser(String username, String email, String fullname, String paswsword, String role) {
        // TODO Auto-generated method stub
        String sql = "INSERT INTO users (username, email, fullname, password, role) VALUES(?, ?, ?, ?, CAST(? AS role))";
        jdbcTemplate.update(sql, username, email, fullname, paswsword, role);
    }

    @Override
    public void deleteUser(String email) {
        // TODO Auto-generated method stub
        String sql = "DELETE FROM users WHERE email = ?";
        jdbcTemplate.update(sql, email);
    }

    @Override
    public int getIdUserByEmail(String email) {
        // TODO Auto-generated method stub
        String sql = "SELECT id FROM users WHERE email = ?";

        try{
            Integer userid = jdbcTemplate.queryForObject(sql, Integer.class, email);
            if (userid != null) {
                return userid;
            } else {
                return -1;
            }
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    private User mapRowToUser(ResultSet resultSet, int rowNum) throws SQLException {
        return new User(
                resultSet.getString("username"),
                resultSet.getString("email"),
                resultSet.getString("fullname"),
                resultSet.getString("password"),
                Role.valueOf(resultSet.getString("role")));
    }
}
