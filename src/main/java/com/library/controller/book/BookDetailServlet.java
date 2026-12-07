package com.library.controller.book;

import com.library.dao.ReviewDAO;
import com.library.model.Book;
import com.library.model.Review;
import com.library.model.User;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

@WebServlet("/book/detail")
public class BookDetailServlet extends HttpServlet {
    private final BookService bookService = new BookService();
    private final ReviewDAO reviewDAO = new ReviewDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String bookIdParam = request.getParameter("id");

        if (bookIdParam == null || bookIdParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/book/list");
            return;
        }

        try {
            int bookId = Integer.parseInt(bookIdParam);
            Optional<Book> bookOpt = bookService.getBookById(bookId);

            if (bookOpt.isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Book not found");
                return;
            }

            Book book = bookOpt.get();

            // Get reviews
            List<Review> reviews = reviewDAO.findByBookId(bookId);

            // Check if current user has already reviewed
            HttpSession session = request.getSession(false);
            boolean hasReviewed = false;
            if (session != null && session.getAttribute("user") != null) {
                User user = (User) session.getAttribute("user");
                hasReviewed = reviewDAO.hasUserReviewed(user.getId(), bookId);
            }

            // Set attributes
            request.setAttribute("book", book);
            request.setAttribute("reviews", reviews);
            request.setAttribute("hasReviewed", hasReviewed);

            // Get related books (same category)
            List<Book> relatedBooks = bookService.getBooksByCategory(
                    book.getCategoryId(), 1, 4).getItems();
            relatedBooks.removeIf(b -> b.getId() == book.getId());
            request.setAttribute("relatedBooks", relatedBooks);

            request.getRequestDispatcher("/WEB-INF/views/book/detail.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/book/list");
        } catch (Exception e) {
            throw new ServletException("Error loading book details", e);
        }
    }
}