package com.library.controller.user;

import com.library.model.User;
import com.library.model.User.Role;
import com.library.model.User.Status;
import com.library.service.UserService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

@WebServlet("/user/manage")
public class UserManageServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(UserManageServlet.class);
    private final UserService userService = new UserService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra quyền admin
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (!currentUser.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        // Lấy tham số
        String keyword = request.getParameter("keyword");
        String pageParam = request.getParameter("page");

        int page = 1;
        if (pageParam != null && !pageParam.isEmpty()) {
            try {
                page = Integer.parseInt(pageParam);
                if (page < 1) page = 1;
            } catch (NumberFormatException e) {
                page = 1;
            }
        }

        int pageSize = 20;
        List<User> users;

        if (keyword != null && !keyword.trim().isEmpty()) {
            users = userService.searchUsers(keyword, page, pageSize);
        } else {
            users = userService.getAllUsers(page, pageSize);
        }

        int totalUsers = userService.countUsers();
        int totalPages = (int) Math.ceil((double) totalUsers / pageSize);

        request.setAttribute("users", users);
        request.setAttribute("currentPage", page);
        request.setAttribute("totalPages", totalPages);
        request.setAttribute("totalUsers", totalUsers);
        request.setAttribute("keyword", keyword);

        request.getRequestDispatcher("/WEB-INF/views/user/manage.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User currentUser = (User) session.getAttribute("user");
        if (!currentUser.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        String action = request.getParameter("action");
        String userIdParam = request.getParameter("userId");

        if (userIdParam == null || userIdParam.isEmpty()) {
            session.setAttribute("errorMessage", "ID người dùng không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/user/manage");
            return;
        }

        try {
            int userId = Integer.parseInt(userIdParam);

            switch (action) {
                case "changeStatus":
                    String statusParam = request.getParameter("status");
                    Status newStatus = Status.valueOf(statusParam);
                    if (userService.changeUserStatus(userId, newStatus)) {
                        session.setAttribute("successMessage", "Cập nhật trạng thái thành công!");
                    } else {
                        session.setAttribute("errorMessage", "Không thể cập nhật trạng thái");
                    }
                    break;

                case "changeRole":
                    String roleParam = request.getParameter("role");
                    Role newRole = Role.valueOf(roleParam);
                    if (userService.changeUserRole(userId, newRole)) {
                        session.setAttribute("successMessage", "Cập nhật quyền thành công!");
                    } else {
                        session.setAttribute("errorMessage", "Không thể cập nhật quyền");
                    }
                    break;

                case "delete":
                    if (userService.deleteUser(userId)) {
                        session.setAttribute("successMessage", "Xóa người dùng thành công!");
                    } else {
                        session.setAttribute("errorMessage", "Không thể xóa người dùng");
                    }
                    break;

                default:
                    session.setAttribute("errorMessage", "Hành động không hợp lệ");
            }

        } catch (Exception e) {
            logger.error("Error managing user", e);
            session.setAttribute("errorMessage", "Lỗi khi quản lý người dùng");
        }

        response.sendRedirect(request.getContextPath() + "/user/manage");
    }
}