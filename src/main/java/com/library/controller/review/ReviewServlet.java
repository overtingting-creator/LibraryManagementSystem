package com.library.controller.review;

import com.library.model.User;
import com.library.service.ReviewService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/review/*")
public class ReviewServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(ReviewServlet.class);
    private final ReviewService reviewService = new ReviewService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            pathInfo = "/add";
        }

        switch (pathInfo) {
            case "/add":
                addReview(request, response);
                break;
            case "/update":
                updateReview(request, response);
                break;
            case "/delete":
                deleteReview(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void addReview(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        String bookIdParam = request.getParameter("bookId");
        String ratingParam = request.getParameter("rating");
        String comment = request.getParameter("comment");

        if (bookIdParam == null || bookIdParam.isEmpty() ||
                ratingParam == null || ratingParam.isEmpty() ||
                comment == null || comment.trim().isEmpty()) {

            session.setAttribute("errorMessage", "Vui lòng điền đầy đủ thông tin đánh giá");
            response.sendRedirect(request.getContextPath() + "/book/detail?id=" + bookIdParam);
            return;
        }

        try {
            int bookId = Integer.parseInt(bookIdParam);
            int rating = Integer.parseInt(ratingParam);

            if (reviewService.addReview(user.getId(), bookId, rating, comment)) {
                session.setAttribute("successMessage", "Đánh giá của bạn đã được gửi thành công!");
            } else {
                session.setAttribute("errorMessage", "Bạn đã đánh giá cuốn sách này rồi hoặc có lỗi xảy ra");
            }

        } catch (NumberFormatException e) {
            session.setAttribute("errorMessage", "Dữ liệu không hợp lệ");
        }

        response.sendRedirect(request.getContextPath() + "/book/detail?id=" + bookIdParam);
    }

    private void updateReview(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String reviewIdParam = request.getParameter("reviewId");
        String ratingParam = request.getParameter("rating");
        String comment = request.getParameter("comment");

        if (reviewIdParam == null || reviewIdParam.isEmpty() ||
                ratingParam == null || ratingParam.isEmpty() ||
                comment == null || comment.trim().isEmpty()) {

            session.setAttribute("errorMessage", "Thông tin không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/book/list");
            return;
        }

        try {
            int reviewId = Integer.parseInt(reviewIdParam);
            int rating = Integer.parseInt(ratingParam);

            if (reviewService.updateReview(reviewId, rating, comment)) {
                session.setAttribute("successMessage", "Cập nhật đánh giá thành công!");
            } else {
                session.setAttribute("errorMessage", "Không thể cập nhật đánh giá");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMessage", "Dữ liệu không hợp lệ");
        }

        response.sendRedirect(request.getContextPath() + "/book/list");
    }

    private void deleteReview(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String reviewIdParam = request.getParameter("reviewId");
        String bookIdParam = request.getParameter("bookId");

        if (reviewIdParam == null || reviewIdParam.isEmpty()) {
            session.setAttribute("errorMessage", "ID đánh giá không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/book/detail?id=" + bookIdParam);
            return;
        }

        try {
            int reviewId = Integer.parseInt(reviewIdParam);

            if (reviewService.deleteReview(reviewId)) {
                session.setAttribute("successMessage", "Xóa đánh giá thành công!");
            } else {
                session.setAttribute("errorMessage", "Không thể xóa đánh giá");
            }
        } catch (NumberFormatException e) {
            session.setAttribute("errorMessage", "Dữ liệu không hợp lệ");
        }

        response.sendRedirect(request.getContextPath() + "/book/detail?id=" + bookIdParam);
    }
}