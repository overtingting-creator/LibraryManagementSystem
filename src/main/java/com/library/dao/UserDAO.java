package com.library.dao;

import com.library.model.User;
import com.library.model.User.Role;
import com.library.model.User.Status;
import com.library.util.PaginationUtil;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UserDAO extends BaseDAO {

    private static final String SELECT_ALL =
            "SELECT * FROM users WHERE 1=1";

    private static final String SELECT_BY_ID =
            "SELECT * FROM users WHERE id = ?";

    private static final String SELECT_BY_USERNAME =
            "SELECT * FROM users WHERE username = ?";

    private static final String SELECT_BY_EMAIL =
            "SELECT * FROM users WHERE email = ?";

    private static final String INSERT_USER =
            "INSERT INTO users (username, password_hash, full_name, email, phone, role, status) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_USER =
            "UPDATE users SET full_name = ?, email = ?, phone = ?, role = ?, status = ? " +
                    "WHERE id = ?";

    private static final String DELETE_USER =
            "DELETE FROM users WHERE id = ?";

    private static final String COUNT_USERS =
            "SELECT COUNT(*) FROM users WHERE 1=1";

    public Optional<User> findById(int id) throws SQLException {
        return Optional.ofNullable(executeQuerySingle(SELECT_BY_ID, this::mapUser, id));
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        return Optional.ofNullable(executeQuerySingle(SELECT_BY_USERNAME, this::mapUser, username));
    }

    public Optional<User> findByEmail(String email) throws SQLException {
        return Optional.ofNullable(executeQuerySingle(SELECT_BY_EMAIL, this::mapUser, email));
    }

    public List<User> findAll() throws SQLException {
        return executeQuery(SELECT_ALL, this::mapUser);
    }

    public List<User> findRecent(int limit) throws SQLException {
        String sql = "SELECT * FROM users ORDER BY created_at DESC LIMIT ?";
        return executeQuery(sql, this::mapUser, limit);
    }

    public List<User> findAllPaginated(int page, int pageSize) throws SQLException {
        String sql = SELECT_ALL + " LIMIT ? OFFSET ?";
        int offset = (page - 1) * pageSize;
        return executeQuery(sql, this::mapUser, pageSize, offset);
    }

    public List<User> searchUsers(String keyword, int page, int pageSize) throws SQLException {
        String sql = SELECT_ALL +
                " AND (username LIKE ? OR full_name LIKE ? OR email LIKE ?) " +
                "LIMIT ? OFFSET ?";
        String searchPattern = "%" + keyword + "%";
        int offset = (page - 1) * pageSize;

        return executeQuery(sql, this::mapUser,
                searchPattern, searchPattern, searchPattern, pageSize, offset);
    }

    public int countUsers() throws SQLException {
        List<Integer> results = executeQuery(COUNT_USERS, rs -> rs.getInt(1));
        return results.isEmpty() ? 0 : results.get(0);
    }

    public int countSearchResults(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username LIKE ? OR full_name LIKE ? OR email LIKE ?";
        String searchPattern = "%" + keyword + "%";

        List<Integer> results = executeQuery(sql, rs -> rs.getInt(1),
                searchPattern, searchPattern, searchPattern);
        return results.isEmpty() ? 0 : results.get(0);
    }

    public int create(User user) throws SQLException {
        Integer id = executeInsert(INSERT_USER,
                user.getUsername(),
                user.getPasswordHash(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getStatus() != null ? user.getStatus().name() : Status.ACTIVE.name()
        );

        if (id != null) {
            user.setId(id);
            return id;
        }
        return -1;
    }

    public boolean update(User user) throws SQLException {
        int rowsAffected = executeUpdate(UPDATE_USER,
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole().name(),
                user.getStatus().name(),
                user.getId()
        );
        return rowsAffected > 0;
    }

    public boolean updatePassword(int userId, String newPasswordHash) throws SQLException {
        String sql = "UPDATE users SET password_hash = ? WHERE id = ?";
        int rowsAffected = executeUpdate(sql, newPasswordHash, userId);
        return rowsAffected > 0;
    }

    public boolean delete(int id) throws SQLException {
        int rowsAffected = executeUpdate(DELETE_USER, id);
        return rowsAffected > 0;
    }

    public boolean existsByUsername(String username) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE username = ?";
        List<Integer> results = executeQuery(sql, rs -> rs.getInt(1), username);
        return !results.isEmpty() && results.get(0) > 0;
    }

    public boolean existsByEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM users WHERE email = ?";
        List<Integer> results = executeQuery(sql, rs -> rs.getInt(1), email);
        return !results.isEmpty() && results.get(0) > 0;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPasswordHash(rs.getString("password_hash"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        user.setPhone(rs.getString("phone"));
        user.setRole(Role.valueOf(rs.getString("role")));
        user.setStatus(Status.valueOf(rs.getString("status")));
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));
        return user;
    }
}