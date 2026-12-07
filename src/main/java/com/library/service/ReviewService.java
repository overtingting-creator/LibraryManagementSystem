package com.library.service;

import com.library.dao.ReviewDAO;
import com.library.model.Review;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;

public class ReviewService {
    private static final Logger logger = LoggerFactory.getLogger(ReviewService.class);
    private final ReviewDAO reviewDAO;

    public ReviewService() {
        this.reviewDAO = new ReviewDAO();
    }

    /**
     * Thêm đánh giá mới
     */
    public boolean addReview(int userId, int bookId, int rating, String comment) {
        try {
            // Validate
            if (rating < 1 || rating > 5) {
                return false;
            }

            if (comment == null || comment.trim().isEmpty()) {
                return false;
            }

            // Kiểm tra đã đánh giá chưa
            if (reviewDAO.hasUserReviewed(userId, bookId)) {
                return false;
            }

            Review review = new Review(userId, bookId, rating, comment);
            return reviewDAO.create(review) > 0;

        } catch (SQLException e) {
            logger.error("Error adding review", e);
            return false;
        }
    }

    /**
     * Cập nhật đánh giá
     */
    public boolean updateReview(int reviewId, int rating, String comment) {
        try {
            if (rating < 1 || rating > 5) {
                return false;
            }

            Review review = new Review();
            review.setId(reviewId);
            review.setRating(rating);
            review.setComment(comment);

            return reviewDAO.update(review);
        } catch (SQLException e) {
            logger.error("Error updating review: " + reviewId, e);
            return false;
        }
    }

    /**
     * Xóa đánh giá
     */
    public boolean deleteReview(int reviewId) {
        try {
            return reviewDAO.delete(reviewId);
        } catch (SQLException e) {
            logger.error("Error deleting review: " + reviewId, e);
            return false;
        }
    }

    /**
     * Lấy đánh giá theo sách
     */
    public List<Review> getReviewsByBook(int bookId) {
        try {
            return reviewDAO.findByBookId(bookId);
        } catch (SQLException e) {
            logger.error("Error getting reviews for book: " + bookId, e);
            return List.of();
        }
    }

    /**
     * Lấy đánh giá theo user
     */
    public List<Review> getReviewsByUser(int userId) {
        try {
            return reviewDAO.findByUserId(userId);
        } catch (SQLException e) {
            logger.error("Error getting reviews for user: " + userId, e);
            return List.of();
        }
    }
}