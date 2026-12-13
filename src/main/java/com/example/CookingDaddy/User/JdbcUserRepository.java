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
        String sql = "SELECT * FROM users WHERE LOWER(Email) = LOWER(?)";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, email);
        return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE LOWER(Username) = LOWER(?)";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, username);
        return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
    }

    public Optional<User> findByUsernameOrEmail(String identifier) {
        String sql = "SELECT * FROM users WHERE LOWER(Username) = LOWER(?) OR LOWER(Email) = LOWER(?)";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser, identifier, identifier);
        return results.size() == 0 ? Optional.empty() : Optional.of(results.get(0));
    }

    @Override
    public List<User> getAllUsers() {
        String sql = "SELECT * FROM users";
        List<User> results = jdbcTemplate.query(sql, this::mapRowToUser);

        if (results == null) {
            return null;
        }

        return results;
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

        try {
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

    @Override
    public List<User> getUserByFilter(String filter) {
        // TODO Auto-generated method stub
        String sql = "SELECT * FROM users WHERE username ILIKE ? OR fullname ILIKE ?";
        String key = "%" + filter + "%";

        try {
            List<User> users = jdbcTemplate.query(sql, this::mapRowToUser, key, key);
            return users;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public int countTotalUsers(String filter) {
        // TODO Auto-generated method stub
        String sql = "SELECT COUNT(*) FROM users WHERE username ILIKE ? OR fullname ILIKE ?";
        String key = "%" + filter + "";

        try {
            int totalUsers = jdbcTemplate.queryForObject(sql, Integer.class, key, key);
            return totalUsers;
        } catch (Exception e) {
            e.printStackTrace();
            return -1;
        }
    }

    @Override
    public List<User> show(String filter, String sort, int start, int show) {
        // TODO Auto-generated method stub
        String key = "%" + filter + "%";
        String sortBy = "";

        if (sort.equals("Desc Username")) {
            sortBy = "username DESC";
        } else if (sort.equals("Asc Username")) {
            sortBy = "username ASC";
        } else if (sort.equals("Desc Fullname")) {
            sortBy = "fullname DESC";
        } else if (sort.equals("Asc Fullname")) {
            sortBy = "fullname ASC";
        } else {
            sortBy = "username ASC";
        }

        String sql = "SELECT * FROM users WHERE username ILIKE ? OR fullname ILIKE ? ORDER BY " + sortBy
                + " LIMIT ? OFFSET ?";

        try {
            List<User> users = jdbcTemplate.query(sql, this::mapRowToUser, key, key, show, start);
            return users;
        } catch (Exception e) {
            // TODO: handle exception
            e.printStackTrace();
            return null;
        }
    }
}
