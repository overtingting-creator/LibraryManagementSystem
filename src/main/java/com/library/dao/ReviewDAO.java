package com.library.dao;

import com.library.model.Review;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public class ReviewDAO extends BaseDAO {

    private static final String SELECT_BY_BOOK =
            "SELECT r.*, u.full_name as user_name " +
                    "FROM reviews r " +
                    "JOIN users u ON r.user_id = u.id " +
                    "WHERE r.book_id = ? ORDER BY r.created_at DESC";

    private static final String SELECT_BY_USER =
            "SELECT r.*, b.title as book_title " +
                    "FROM reviews r " +
                    "JOIN books b ON r.book_id = b.id " +
                    "WHERE r.user_id = ? ORDER BY r.created_at DESC";

    private static final String INSERT_REVIEW =
            "INSERT INTO reviews (user_id, book_id, rating, comment) VALUES (?, ?, ?, ?)";

    private static final String UPDATE_REVIEW =
            "UPDATE reviews SET rating = ?, comment = ? WHERE id = ?";

    private static final String DELETE_REVIEW =
            "DELETE FROM reviews WHERE id = ?";

    private static final String CHECK_USER_REVIEW =
            "SELECT COUNT(*) FROM reviews WHERE user_id = ? AND book_id = ?";

    private static final String GET_AVERAGE_RATING =
            "SELECT COALESCE(AVG(rating), 0) FROM reviews WHERE book_id = ?";

    public List<Review> findByBookId(int bookId) throws SQLException {
        return executeQuery(SELECT_BY_BOOK, this::mapReview, bookId);
    }

    public List<Review> findByUserId(int userId) throws SQLException {
        return executeQuery(SELECT_BY_USER, this::mapReview, userId);
    }

    public int create(Review review) throws SQLException {
        Integer id = executeInsert(INSERT_REVIEW,
                review.getUserId(),
                review.getBookId(),
                review.getRating(),
                review.getComment());

        if (id != null) {
            review.setId(id);
            return id;
        }
        return -1;
    }

    public boolean update(Review review) throws SQLException {
        int rowsAffected = executeUpdate(UPDATE_REVIEW,
                review.getRating(),
                review.getComment(),
                review.getId());
        return rowsAffected > 0;
    }

    public boolean delete(int id) throws SQLException {
        int rowsAffected = executeUpdate(DELETE_REVIEW, id);
        return rowsAffected > 0;
    }

    public boolean hasUserReviewed(int userId, int bookId) throws SQLException {
        List<Integer> results = executeQuery(CHECK_USER_REVIEW,
                rs -> rs.getInt(1), userId, bookId);
        return !results.isEmpty() && results.get(0) > 0;
    }

    public double getAverageRating(int bookId) throws SQLException {
        List<Double> results = executeQuery(GET_AVERAGE_RATING,
                rs -> rs.getDouble(1), bookId);
        return results.isEmpty() ? 0.0 : results.get(0);
    }

    private Review mapReview(ResultSet rs) throws SQLException {
        Review review = new Review();
        review.setId(rs.getInt("id"));
        review.setUserId(rs.getInt("user_id"));
        review.setBookId(rs.getInt("book_id"));
        review.setRating(rs.getInt("rating"));
        review.setComment(rs.getString("comment"));
        review.setCreatedAt(rs.getTimestamp("created_at"));

        // Additional fields from JOIN
        try {
            review.setUserName(rs.getString("user_name"));
        } catch (SQLException e) {
            // Column not in result set
        }

        try {
            review.setBookTitle(rs.getString("book_title"));
        } catch (SQLException e) {
            // Column not in result set
        }

        return review;
    }
}