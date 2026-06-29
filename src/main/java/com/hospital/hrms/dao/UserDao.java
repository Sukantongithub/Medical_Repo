package com.hospital.hrms.dao;

import com.hospital.hrms.database.ConnectionFactory;
import com.hospital.hrms.model.User;
import com.hospital.hrms.model.UserRole;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Optional;

public class UserDao {

    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, full_name, password_hash, role, active FROM users WHERE username = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.setString(1, username);
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                if (!resultSet.next()) {
                    return Optional.empty();
                }
                User user = new User();
                user.setId(resultSet.getLong("id"));
                user.setUsername(resultSet.getString("username"));
                user.setFullName(resultSet.getString("full_name"));
                user.setPasswordHash(resultSet.getString("password_hash"));
                user.setRole(UserRole.valueOf(resultSet.getString("role")));
                user.setActive(resultSet.getBoolean("active"));
                return Optional.of(user);
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Failed to load user", exception);
        }
    }
}
