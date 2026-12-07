package com.library.controller.category;

import com.library.dao.CategoryDAO;
import com.library.model.Category;
import com.library.model.User;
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

@WebServlet("/category/*")
public class CategoryServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(CategoryServlet.class);
    private final CategoryDAO categoryDAO = new CategoryDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/") || pathInfo.equals("/list")) {
            listCategories(request, response);
        } else if (pathInfo.equals("/manage")) {
            manageCategories(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || pathInfo.equals("/")) {
            pathInfo = "/add";
        }

        switch (pathInfo) {
            case "/add":
                addCategory(request, response);
                break;
            case "/update":
                updateCategory(request, response);
                break;
            case "/delete":
                deleteCategory(request, response);
                break;
            default:
                response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void listCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Category> categories = categoryDAO.findAll();
            request.setAttribute("categories", categories);
            // Chuyển hướng đến book/list.jsp vì không có category/list.jsp
            request.setAttribute("showCategories", true);
            request.getRequestDispatcher("/WEB-INF/views/book/list.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Error listing categories", e);
            throw new ServletException(e);
        }
    }

    private void manageCategories(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Kiểm tra quyền admin
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        try {
            List<Category> categories = categoryDAO.findAll();
            request.setAttribute("categories", categories);
            // Sử dụng admin/dashboard.jsp có sẵn
            request.setAttribute("activePage", "category");
            request.getRequestDispatcher("/WEB-INF/views/admin/dashboard.jsp").forward(request, response);
        } catch (Exception e) {
            logger.error("Error managing categories", e);
            throw new ServletException(e);
        }
    }

    private void addCategory(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        String name = request.getParameter("name");
        String description = request.getParameter("description");

        if (name == null || name.trim().isEmpty()) {
            session.setAttribute("errorMessage", "Tên thể loại không được để trống");
            response.sendRedirect(request.getContextPath() + "/category/manage");
            return;
        }

        Category category = new Category(name, description);

        try {
            if (categoryDAO.create(category) > 0) {
                session.setAttribute("successMessage", "Thêm thể loại thành công!");
            } else {
                session.setAttribute("errorMessage", "Không thể thêm thể loại");
            }
        } catch (Exception e) {
            logger.error("Error adding category", e);
            session.setAttribute("errorMessage", "Lỗi khi thêm thể loại");
        }

        response.sendRedirect(request.getContextPath() + "/category/manage");
    }

    private void updateCategory(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        String idParam = request.getParameter("id");
        String name = request.getParameter("name");
        String description = request.getParameter("description");

        if (idParam == null || idParam.isEmpty() || name == null || name.trim().isEmpty()) {
            session.setAttribute("errorMessage", "Thông tin không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/category/manage");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);
            Category category = new Category();
            category.setId(id);
            category.setName(name);
            category.setDescription(description);

            if (categoryDAO.update(category)) {
                session.setAttribute("successMessage", "Cập nhật thể loại thành công!");
            } else {
                session.setAttribute("errorMessage", "Không thể cập nhật thể loại");
            }
        } catch (Exception e) {
            logger.error("Error updating category", e);
            session.setAttribute("errorMessage", "Lỗi khi cập nhật thể loại");
        }

        response.sendRedirect(request.getContextPath() + "/category/manage");
    }

    private void deleteCategory(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isEmpty()) {
            session.setAttribute("errorMessage", "ID không hợp lệ");
            response.sendRedirect(request.getContextPath() + "/category/manage");
            return;
        }

        try {
            int id = Integer.parseInt(idParam);

            // Kiểm tra xem thể loại có sách không
            if (categoryDAO.hasBooks(id)) {
                session.setAttribute("errorMessage", "Không thể xóa thể loại đang có sách");
            } else if (categoryDAO.delete(id)) {
                session.setAttribute("successMessage", "Xóa thể loại thành công!");
            } else {
                session.setAttribute("errorMessage", "Không thể xóa thể loại");
            }
        } catch (Exception e) {
            logger.error("Error deleting category", e);
            session.setAttribute("errorMessage", "Lỗi khi xóa thể loại");
        }

        response.sendRedirect(request.getContextPath() + "/category/manage");
    }
}