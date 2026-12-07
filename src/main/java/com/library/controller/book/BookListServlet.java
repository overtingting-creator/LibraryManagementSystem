package com.library.controller.book;

import com.library.model.Book;
import com.library.model.Category;
import com.library.service.BookService;
import com.library.util.PaginationUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;

@WebServlet("/book/list")
public class BookListServlet extends HttpServlet {
    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get parameters
        String keyword = request.getParameter("keyword");
        String categoryIdParam = request.getParameter("categoryId");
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

        int pageSize = 12; // Books per page
        PaginationUtil.PaginatedResult<Book> result;

        if (categoryIdParam != null && !categoryIdParam.isEmpty()) {
            int categoryId = Integer.parseInt(categoryIdParam);
            result = bookService.getBooksByCategory(categoryId, page, pageSize);
        } else {
            result = bookService.searchBooks(keyword, page, pageSize);
        }

        // Get all categories for filter
        List<Category> categories = bookService.getAllCategories();

        // Set attributes
        request.setAttribute("books", result.getItems());
        request.setAttribute("currentPage", result.getCurrentPage());
        request.setAttribute("totalPages", result.getTotalPages());
        request.setAttribute("totalItems", result.getTotalItems());
        request.setAttribute("pageSize", pageSize);
        request.setAttribute("keyword", keyword);
        request.setAttribute("categoryId", categoryIdParam);
        request.setAttribute("categories", categories);

        request.getRequestDispatcher("/WEB-INF/views/book/list.jsp").forward(request, response);
    }
}