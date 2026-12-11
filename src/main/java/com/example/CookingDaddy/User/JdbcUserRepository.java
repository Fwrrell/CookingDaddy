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

    public User createUser(User user) throws Exception {
        String sql = "INSERT INTO users(username, email, fullname, password, role) VALUES (?, ?, ?, ?, ?::role)";
        jdbcTemplate.update(sql, user.getUsername(), user.getEmail(), user.getFullname(), user.getPassword(), user.getRole().name());
		return user;
    }

    public Optional<User> findByEmail(String email) {
        String sql = "SELECT * FROM users WHERE Email = ?";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, email);
        return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE Username = ?";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, username);
        return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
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
    public Integer updateProfile(int userID, String fullname, String username,
                         String email, String location, String bio){
        String sql="""
                UPDATE USERS
                SET Fullname= ?,
                Username= ?,
                Email= ?,
                Location= ?,
                Bio= ?
                WHERE ID= ?
                """;
                return  jdbcTemplate.update(sql,fullname,username,email,location,bio,userID);
    }

}
