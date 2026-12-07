package com.library.controller.borrow;

import com.library.model.Book;
import com.library.model.BorrowRecord;
import com.library.model.User;
import com.library.service.BookService;
import com.library.service.BorrowService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.time.LocalDate;
import java.util.Optional;

@WebServlet("/borrow/request")
public class BorrowRequestServlet extends HttpServlet {
    private final BorrowService borrowService = new BorrowService();
    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bookIdParam = request.getParameter("bookId");

        if (bookIdParam != null && !bookIdParam.isEmpty()) {
            int bookId = Integer.parseInt(bookIdParam);
            Optional<Book> bookOpt = bookService.getBookById(bookId);

            if (bookOpt.isPresent()) {
                request.setAttribute("book", bookOpt.get());
                request.getRequestDispatcher("/WEB-INF/views/borrow/request.jsp").forward(request, response);
                return;
            }
        }

        response.sendRedirect(request.getContextPath() + "/book/list");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        String bookIdParam = request.getParameter("bookId");

        if (bookIdParam == null || bookIdParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/book/list");
            return;
        }

        int bookId = Integer.parseInt(bookIdParam);

        // Create borrow record
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(14); // 2 weeks borrowing period

        BorrowService.BorrowResult result = borrowService.borrowBook(
                user.getId(), bookId, borrowDate, dueDate);

        if (result.isSuccess()) {
            session.setAttribute("successMessage", "Mượn sách thành công! Hạn trả: " + dueDate);
            response.sendRedirect(request.getContextPath() + "/borrow/history");
        } else {
            request.setAttribute("error", result.getMessage());
            request.setAttribute("bookId", bookId);
            request.getRequestDispatcher("/WEB-INF/views/borrow/request.jsp").forward(request, response);
        }
    }
}