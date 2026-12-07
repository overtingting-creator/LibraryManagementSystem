package com.library.controller;

import com.library.dao.BookDAO;
import com.library.dao.CategoryDAO;
import com.library.dao.UserDAO;
import com.library.model.Book;
import com.library.model.Category;
import com.library.model.HomeConfig;
import com.library.service.HomeConfigService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet({"/home", "/index", ""})
public class HomeServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(HomeServlet.class);
    private final BookDAO bookDAO = new BookDAO();
    private final CategoryDAO categoryDAO = new CategoryDAO();
    private final UserDAO userDAO = new UserDAO();
    private final HomeConfigService homeConfigService = new HomeConfigService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            // Nhận tham số sắp xếp thời gian tuần - tháng - năm cho top thuê & top bán chạy
            String borrowPeriod = request.getParameter("borrowPeriod");
            if (borrowPeriod == null || (!borrowPeriod.equals("week") && !borrowPeriod.equals("month") && !borrowPeriod.equals("year"))) {
                borrowPeriod = "week";
            }

            String salesPeriod = request.getParameter("salesPeriod");
            if (salesPeriod == null || (!salesPeriod.equals("week") && !salesPeriod.equals("month") && !salesPeriod.equals("year"))) {
                salesPeriod = "month";
            }

            // Lấy 10 sách mới nhất
            List<Book> latestBooks = bookDAO.findAllPaginated(1, 10);
            int totalBooks = bookDAO.countBooks();

            // Lấy 10 sách nổi bật (theo rating cao và lượt review)
            List<Book> featuredBooks = bookDAO.findFeaturedBooks(10);
            if (featuredBooks.isEmpty() && !latestBooks.isEmpty()) {
                featuredBooks = latestBooks.subList(0, Math.min(10, latestBooks.size()));
            }

            // Lấy Top sách được thuê / mượn nhiều nhất theo tuần - tháng - năm (10 cuốn)
            List<Book> topBorrowedBooks = bookDAO.findTopBorrowedBooks(borrowPeriod, 10);
            if (topBorrowedBooks.isEmpty() && !latestBooks.isEmpty()) {
                topBorrowedBooks = latestBooks.subList(0, Math.min(10, latestBooks.size()));
            }

            // Lấy Top sách bán chạy nhất theo tuần - tháng - năm (10 cuốn)
            List<Book> topSellingBooks = bookDAO.findTopSellingBooks(salesPeriod, 10);
            if (topSellingBooks.isEmpty() && !latestBooks.isEmpty()) {
                topSellingBooks = latestBooks.subList(0, Math.min(10, latestBooks.size()));
            }

            // Lấy danh mục thể loại
            List<Category> categories = categoryDAO.findAll();

            // Lấy số lượng người dùng
            int totalUsers = userDAO.countUsers();

            request.setAttribute("latestBooks", latestBooks != null ? latestBooks : new ArrayList<>());
            request.setAttribute("featuredBooks", featuredBooks != null ? featuredBooks : new ArrayList<>());
            request.setAttribute("topBorrowedBooks", topBorrowedBooks != null ? topBorrowedBooks : new ArrayList<>());
            request.setAttribute("topSellingBooks", topSellingBooks != null ? topSellingBooks : new ArrayList<>());
            request.setAttribute("borrowPeriod", borrowPeriod);
            request.setAttribute("salesPeriod", salesPeriod);
            request.setAttribute("categories", categories != null ? categories : new ArrayList<>());
            request.setAttribute("totalBooks", totalBooks);
            request.setAttribute("totalUsers", totalUsers);

        } catch (Exception e) {
            logger.error("Error loading home page database content", e);
            request.setAttribute("latestBooks", new ArrayList<>());
            request.setAttribute("featuredBooks", new ArrayList<>());
            request.setAttribute("topBorrowedBooks", new ArrayList<>());
            request.setAttribute("topSellingBooks", new ArrayList<>());
            request.setAttribute("borrowPeriod", "week");
            request.setAttribute("salesPeriod", "month");
            request.setAttribute("categories", new ArrayList<>());
            request.setAttribute("totalBooks", 0);
            request.setAttribute("totalUsers", 0);
        }

        // Cấu hình Slide và Popup do admin quản lý
        try {
            HomeConfig homeConfig = homeConfigService.getHomeConfig();
            request.setAttribute("homeConfig", homeConfig);
        } catch (Exception e) {
            logger.error("Error loading home config", e);
        }

        request.getRequestDispatcher("/WEB-INF/views/index.jsp").forward(request, response);
    }
}