package com.auction.service;

import java.sql.SQLException;

import com.auction.dao.UserDAO;
import com.auction.model.User;
import com.auction.util.PasswordUtil;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public String register(String fullName, String email, String password, String confirmPassword) {
        if (fullName == null || fullName.trim().isEmpty())
            return "ERROR: Full name is required";
        if (email == null || !email.contains("@"))
            return "ERROR: Valid email is required";
        if (password == null || password.length() < 6)
            return "ERROR: Password must be at least 6 characters";
        if (!password.equals(confirmPassword))
            return "ERROR: Passwords do not match";

        try {
            String hashedPassword = PasswordUtil.hashPassword(password);
            User user = new User(fullName.trim(), email.trim().toLowerCase(), hashedPassword);
            boolean success = userDAO.registerUser(user);
            if (success) {
                return "SUCCESS:" + user.getUserId() + ":" + user.getFullName();
            } else {
                return "ERROR: Email already registered!";
            }
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }

    public User login(String email, String password) {
        if (email == null || password == null) return null;
        try {
            User user = userDAO.getUserByEmail(email.trim().toLowerCase());
            if (user == null) return null;
            if (PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                return user;
            }
        } catch (SQLException e) {
            System.err.println("Login error: " + e.getMessage());
        }
        return null;
    }

    public String changePassword(int userId, String oldPassword, String newPassword, String confirmNew) {
        if (!newPassword.equals(confirmNew))
            return "ERROR: New passwords do not match";
        if (newPassword.length() < 6)
            return "ERROR: Password must be at least 6 characters";
        try {
            UserDAO dao = new UserDAO();
            User user = dao.getUserById(userId);
            if (user == null) return "ERROR: User not found";
            if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash()))
                return "ERROR: Current password is incorrect";
            String newHash = PasswordUtil.hashPassword(newPassword);
            boolean updated = dao.changePassword(userId, newHash);
            return updated ? "SUCCESS: Password changed!" : "ERROR: Update failed";
        } catch (SQLException e) {
            return "ERROR: " + e.getMessage();
        }
    }
}
