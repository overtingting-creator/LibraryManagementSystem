package com.library.dao;

import com.library.model.Category;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CategoryDAO extends BaseDAO {

    private static final String SELECT_ALL =
            "SELECT * FROM categories ORDER BY name";

    private static final String SELECT_BY_ID =
            "SELECT * FROM categories WHERE id = ?";

    private static final String INSERT_CATEGORY =
            "INSERT INTO categories (name, description) VALUES (?, ?)";

    private static final String UPDATE_CATEGORY =
            "UPDATE categories SET name = ?, description = ? WHERE id = ?";

    private static final String DELETE_CATEGORY =
            "DELETE FROM categories WHERE id = ?";

    private static final String COUNT_BOOKS_IN_CATEGORY =
            "SELECT COUNT(*) FROM books WHERE category_id = ?";

    public List<Category> findAll() throws SQLException {
        return executeQuery(SELECT_ALL, this::mapCategory);
    }

    public java.util.Map<String, Integer> getCategoryBookCounts() throws SQLException {
        String sql = "SELECT c.name, COUNT(b.id) as book_count FROM categories c " +
                     "LEFT JOIN books b ON c.id = b.category_id GROUP BY c.id, c.name";
        java.util.Map<String, Integer> map = new java.util.LinkedHashMap<>();
        try (java.sql.Connection conn = getConnection();
             java.sql.PreparedStatement ps = conn.prepareStatement(sql);
             java.sql.ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString("name"), rs.getInt("book_count"));
            }
        }
        return map;
    }

    public Optional<Category> findById(int id) throws SQLException {
        return Optional.ofNullable(executeQuerySingle(SELECT_BY_ID, this::mapCategory, id));
    }

    public int create(Category category) throws SQLException {
        Integer id = executeInsert(INSERT_CATEGORY,
                category.getName(),
                category.getDescription());

        if (id != null) {
            category.setId(id);
            return id;
        }
        return -1;
    }

    public boolean update(Category category) throws SQLException {
        int rowsAffected = executeUpdate(UPDATE_CATEGORY,
                category.getName(),
                category.getDescription(),
                category.getId());
        return rowsAffected > 0;
    }

    public boolean delete(int id) throws SQLException {
        int rowsAffected = executeUpdate(DELETE_CATEGORY, id);
        return rowsAffected > 0;
    }

    public boolean hasBooks(int categoryId) throws SQLException {
        List<Integer> results = executeQuery(COUNT_BOOKS_IN_CATEGORY,
                rs -> rs.getInt(1), categoryId);
        return !results.isEmpty() && results.get(0) > 0;
    }

    private Category mapCategory(ResultSet rs) throws SQLException {
        Category category = new Category();
        category.setId(rs.getInt("id"));
        category.setName(rs.getString("name"));
        category.setDescription(rs.getString("description"));
        category.setCreatedAt(rs.getTimestamp("created_at"));
        return category;
    }
}