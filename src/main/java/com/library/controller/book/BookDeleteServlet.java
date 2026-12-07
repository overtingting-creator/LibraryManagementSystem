package com.library.controller.book;

import com.library.model.User;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/book/delete")
public class BookDeleteServlet extends HttpServlet {
    private final BookService bookService = new BookService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Kiểm tra quyền
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isLibrarian()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        String bookIdParam = request.getParameter("id");

        if (bookIdParam == null || bookIdParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/book/list");
            return;
        }

        try {
            int bookId = Integer.parseInt(bookIdParam);

            if (bookService.deleteBook(bookId)) {
                session.setAttribute("successMessage", "Xóa sách thành công!");
            } else {
                session.setAttribute("errorMessage", "Không thể xóa sách. Sách có thể đang được mượn.");
            }

            response.sendRedirect(request.getContextPath() + "/book/list");

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/book/list");
        }
    }
}