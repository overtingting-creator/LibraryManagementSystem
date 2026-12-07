package com.library.controller.report;

import com.library.model.User;
import com.library.service.ReportService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.Map;

@WebServlet({"/report/statistics", "/admin/dashboard"})
public class ReportServlet extends HttpServlet {
    private final ReportService reportService = new ReportService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra quyền admin/librarian
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isLibrarian()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // Lấy thống kê
        Map<String, Object> stats = reportService.getOverviewStats();
        request.setAttribute("stats", stats);

        // Lấy nhật ký mượn sách gần đây (10 bản ghi gần nhất)
        request.setAttribute("recentBorrows", reportService.getRecentBorrowRecords(10));

        // Lấy danh sách thành viên mới đăng ký gần đây (8 người gần nhất)
        request.setAttribute("recentUsers", reportService.getRecentRegisteredUsers(8));

        // Lấy cơ cấu thể loại phục vụ đồ thị
        request.setAttribute("categoryStats", reportService.getCategoryDistribution());

        request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
    }
}