package com.hospital.hrms.service;

import com.hospital.hrms.dao.UserDao;
import com.hospital.hrms.model.User;
import com.hospital.hrms.util.PasswordUtil;

import java.util.Optional;

public class AuthService {
    private final UserDao userDao = new UserDao();

    public Optional<User> authenticate(String username, String password) {
        if (username == null || password == null) {
            return Optional.empty();
        }

        return userDao.findByUsername(username.trim())
                .filter(User::isActive)
                .filter(user -> PasswordUtil.matches(password, user.getPasswordHash()));
    }
}
