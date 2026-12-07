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
import java.util.List;
import java.util.Optional;

public class UserService {
    private static final Logger logger = LoggerFactory.getLogger(UserService.class);
    private final UserDAO userDAO;

    public UserService() {
        this.userDAO = new UserDAO();
    }

    /**
     * Lấy thông tin user theo ID
     */
    public Optional<User> getUserById(int userId) {
        try {
            return userDAO.findById(userId);
        } catch (SQLException e) {
            logger.error("Error getting user by ID: " + userId, e);
            return Optional.empty();
        }
    }

    /**
     * Lấy tất cả users với phân trang
     */
    public List<User> getAllUsers(int page, int pageSize) {
        try {
            return userDAO.findAllPaginated(page, pageSize);
        } catch (SQLException e) {
            logger.error("Error getting all users", e);
            return List.of();
        }
    }

    /**
     * Tìm kiếm users
     */
    public List<User> searchUsers(String keyword, int page, int pageSize) {
        try {
            return userDAO.searchUsers(keyword, page, pageSize);
        } catch (SQLException e) {
            logger.error("Error searching users", e);
            return List.of();
        }
    }

    /**
     * Cập nhật thông tin user
     */
    public boolean updateUser(User user) {
        try {
            // Validate
            if (!ValidationUtil.isValidFullName(user.getFullName())) {
                return false;
            }

            if (!ValidationUtil.isValidEmail(user.getEmail())) {
                return false;
            }

            return userDAO.update(user);
        } catch (SQLException e) {
            logger.error("Error updating user: " + user.getId(), e);
            return false;
        }
    }

    /**
     * Cập nhật profile cho user
     */
    public boolean updateProfile(int userId, String fullName, String email, String phone) {
        try {
            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return false;
            }

            User user = userOpt.get();
            user.setFullName(fullName);
            user.setEmail(email);
            user.setPhone(phone);

            return userDAO.update(user);
        } catch (SQLException e) {
            logger.error("Error updating profile for user: " + userId, e);
            return false;
        }
    }

    /**
     * Đổi mật khẩu
     */
    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        try {
            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return false;
            }

            User user = userOpt.get();

            // Kiểm tra mật khẩu cũ
            if (!PasswordUtil.verifyPassword(oldPassword, user.getPasswordHash())) {
                return false;
            }

            // Validate mật khẩu mới
            if (!ValidationUtil.isValidPassword(newPassword)) {
                return false;
            }

            // Hash mật khẩu mới
            String newPasswordHash = PasswordUtil.hashPassword(newPassword);

            return userDAO.updatePassword(userId, newPasswordHash);
        } catch (SQLException e) {
            logger.error("Error changing password for user: " + userId, e);
            return false;
        }
    }

    /**
     * Xóa user (chỉ admin)
     */
    public boolean deleteUser(int userId) {
        try {
            return userDAO.delete(userId);
        } catch (SQLException e) {
            logger.error("Error deleting user: " + userId, e);
            return false;
        }
    }

    /**
     * Thay đổi trạng thái user (ban/unban)
     */
    public boolean changeUserStatus(int userId, Status newStatus) {
        try {
            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return false;
            }

            User user = userOpt.get();
            user.setStatus(newStatus);

            return userDAO.update(user);
        } catch (SQLException e) {
            logger.error("Error changing status for user: " + userId, e);
            return false;
        }
    }

    /**
     * Thay đổi role của user
     */
    public boolean changeUserRole(int userId, Role newRole) {
        try {
            Optional<User> userOpt = userDAO.findById(userId);
            if (userOpt.isEmpty()) {
                return false;
            }

            User user = userOpt.get();
            user.setRole(newRole);

            return userDAO.update(user);
        } catch (SQLException e) {
            logger.error("Error changing role for user: " + userId, e);
            return false;
        }
    }

    /**
     * Đếm tổng số users
     */
    public int countUsers() {
        try {
            return userDAO.countUsers();
        } catch (SQLException e) {
            logger.error("Error counting users", e);
            return 0;
        }
    }
}