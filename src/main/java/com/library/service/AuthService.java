package com.library.service;

import com.library.dao.UserDAO;
import com.library.model.User;
import com.library.model.User.Role;
import com.library.model.User.Status;
import com.library.util.PasswordUtil;
import com.library.util.ValidationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.Optional;

public class AuthService {
    private static final Logger logger = LoggerFactory.getLogger(AuthService.class);
    private final UserDAO userDAO;

    public AuthService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Authenticate user with username and password
     */
    public AuthResult login(String username, String password) {
        try {
            Optional<User> userOpt = userDAO.findByUsername(username);

            if (userOpt.isEmpty()) {
                return AuthResult.failure("Tên đăng nhập không tồn tại");
            }

            User user = userOpt.get();

            if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
                return AuthResult.failure("Mật khẩu không chính xác");
            }

            if (user.getStatus() != Status.ACTIVE) {
                return AuthResult.failure("Tài khoản đã bị khóa hoặc vô hiệu hóa");
            }

            return AuthResult.success(user);

        } catch (SQLException e) {
            logger.error("Error during login", e);
            return AuthResult.failure("Lỗi hệ thống, vui lòng thử lại sau");
        }
    }

    /**
     * Register new user
     */
    public AuthResult register(String username, String password, String confirmPassword,
                               String fullName, String email, String phone) {
        try {
            // Validate input
            if (!ValidationUtil.isValidUsername(username)) {
                return AuthResult.failure("Username phải từ 3-50 ký tự, chỉ chứa chữ, số và dấu gạch dưới");
            }

            if (!ValidationUtil.isValidPassword(password)) {
                return AuthResult.failure("Mật khẩu phải có ít nhất 6 ký tự");
            }

            if (!password.equals(confirmPassword)) {
                return AuthResult.failure("Mật khẩu xác nhận không khớp");
            }

            if (!ValidationUtil.isValidEmail(email)) {
                return AuthResult.failure("Email không hợp lệ");
            }

            if (!ValidationUtil.isValidFullName(fullName)) {
                return AuthResult.failure("Họ tên không được để trống");
            }

            // Check if username exists
            if (userDAO.existsByUsername(username)) {
                return AuthResult.failure("Username đã tồn tại");
            }

            // Check if email exists
            if (userDAO.existsByEmail(email)) {
                return AuthResult.failure("Email đã được sử dụng");
            }

            // Create new user
            User user = new User();
            user.setUsername(username);
            user.setPasswordHash(PasswordUtil.hashPassword(password));
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);
            user.setRole(Role.MEMBER);
            user.setStatus(Status.ACTIVE);

            int userId = userDAO.create(user);

            if (userId > 0) {
                user.setId(userId);
                return AuthResult.success(user);
            } else {
                return AuthResult.failure("Không thể tạo tài khoản");
            }

        } catch (SQLException e) {
            logger.error("Error during registration", e);
            return AuthResult.failure("Lỗi hệ thống, vui lòng thử lại sau");
        }
    }

    /**
     * Change password
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try {
            Optional<User> userOpt = userDAO.findById(userId);

            if (userOpt.isEmpty()) {
                return false;
            }

            User user = userOpt.get();

            if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
                return false;
            }

            if (!ValidationUtil.isValidPassword(newPassword)) {
                return false;
            }

            String newPasswordHash = PasswordUtil.hashPassword(newPassword);
            return userDAO.updatePassword(userId, newPasswordHash);

        } catch (SQLException e) {
            logger.error("Error changing password", e);
            return false;
        }
    }

    /**
     * Reset password (forgot password feature)
     */
    public AuthResult resetPassword(String email) {
        try {
            Optional<User> userOpt = userDAO.findByEmail(email);

            if (userOpt.isEmpty()) {
                return AuthResult.failure("Email không tồn tại trong hệ thống");
            }

            User user = userOpt.get();
            String temporaryPassword = PasswordUtil.generateTemporaryPassword();
            String hashedPassword = PasswordUtil.hashPassword(temporaryPassword);

            if (userDAO.updatePassword(user.getId(), hashedPassword)) {
                // In real application, send email with temporary password
                logger.info("Temporary password for user {}: {}", user.getUsername(), temporaryPassword);
                return AuthResult.success(null, "Mật khẩu tạm thời đã được gửi đến email của bạn");
            }

            return AuthResult.failure("Không thể reset mật khẩu");

        } catch (SQLException e) {
            logger.error("Error resetting password", e);
            return AuthResult.failure("Lỗi hệ thống, vui lòng thử lại sau");
        }
    }

    /**
     * Result wrapper for auth operations
     */
    public static class AuthResult {
        private final boolean success;
        private final String message;
        private final User user;

        private AuthResult(boolean success, String message, User user) {
            this.success = success;
            this.message = message;
            this.user = user;
        }

        public static AuthResult success(User user) {
            return new AuthResult(true, "Success", user);
        }

        public static AuthResult success(User user, String message) {
            return new AuthResult(true, message, user);
        }

        public static AuthResult failure(String message) {
            return new AuthResult(false, message, null);
        }

        public boolean isSuccess() { return success; }
        public String getMessage() { return message; }
        public User getUser() { return user; }
    }
}