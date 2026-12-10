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

    public void store(User user) throws Exception{
        String sql = "INSERT INTO users (username, email, fullname, password, role) VALUES (?, ?, ?, ?, ?)";
        jdbcTemplate.update(sql, user.getUsername(), user.getEmail(), user.getFullname(), user.getPassword(), user.getRole());
    }

    public Optional<User> findByUsernameOrEmail(String identifier) {
        String sql = "SELECT * FROM users WHERE Username = ? OR Email = ?";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, identifier, identifier);
        return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
    }

    private User mapRowToUser(ResultSet resultSet, int rowNum) throws SQLException {
        return new User(
            resultSet.getString("username"),
            resultSet.getString("email"),
            resultSet.getString("fullname"),
            resultSet.getString("password"),
			Role.valueOf(resultSet.getString("role")),
            resultSet.getInt("id")
        );
    }

}
