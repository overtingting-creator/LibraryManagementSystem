package com.library.controller.book;

import com.library.model.Book;
import com.library.model.Category;
import com.library.service.BookService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@WebServlet("/book/add")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024, // 1 MB
        maxFileSize = 1024 * 1024 * 10,  // 10 MB
        maxRequestSize = 1024 * 1024 * 15 // 15 MB
)
public class BookAddServlet extends HttpServlet {
    private final BookService bookService = new BookService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Category> categories = bookService.getAllCategories();
        request.setAttribute("categories", categories);

        request.getRequestDispatcher("/WEB-INF/views/book/form.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        // Get form data
        String title = request.getParameter("title");
        String author = request.getParameter("author");
        String publisher = request.getParameter("publisher");
        String isbn = request.getParameter("isbn");
        String categoryIdParam = request.getParameter("categoryId");
        String description = request.getParameter("description");
        String quantityParam = request.getParameter("quantity");
        String publishedYearParam = request.getParameter("publishedYear");

        // Validate input
        List<Category> categories = bookService.getAllCategories();
        request.setAttribute("categories", categories);

        if (title == null || title.trim().isEmpty() ||
                author == null || author.trim().isEmpty() ||
                categoryIdParam == null || categoryIdParam.isEmpty() ||
                quantityParam == null || quantityParam.isEmpty()) {

            request.setAttribute("error", "Vui lòng điền đầy đủ thông tin bắt buộc");
            request.setAttribute("book", createBookFromRequest(request));
            request.getRequestDispatcher("/WEB-INF/views/book/form.jsp").forward(request, response);
            return;
        }

        // Create book object
        Book book = new Book();
        book.setTitle(title);
        book.setAuthor(author);
        book.setPublisher(publisher);
        book.setIsbn(isbn);
        book.setCategoryId(Integer.parseInt(categoryIdParam));
        book.setDescription(description);
        book.setQuantity(Integer.parseInt(quantityParam));
        book.setAvailableQuantity(Integer.parseInt(quantityParam));

        if (publishedYearParam != null && !publishedYearParam.isEmpty()) {
            book.setPublishedYear(Integer.parseInt(publishedYearParam));
        }

        // Handle file upload
        Part filePart = request.getPart("coverImage");
        if (filePart != null && filePart.getSize() > 0) {
            String fileName = saveUploadedFile(filePart, request);
            if (fileName != null) {
                book.setCoverImage(fileName);
            }
        }

        // Save book
        if (bookService.createBook(book)) {
            request.getSession().setAttribute("successMessage", "Thêm sách thành công!");
            response.sendRedirect(request.getContextPath() + "/book/detail?id=" + book.getId());
        } else {
            request.setAttribute("error", "Không thể thêm sách. Vui lòng thử lại.");
            request.setAttribute("book", book);
            request.getRequestDispatcher("/WEB-INF/views/book/form.jsp").forward(request, response);
        }
    }

    private String saveUploadedFile(Part filePart, HttpServletRequest request) {
        try {
            String fileName = UUID.randomUUID().toString() + "_" +
                    Paths.get(filePart.getSubmittedFileName()).getFileName().toString();
            String uploadDir = request.getServletContext().getRealPath("/uploads/books");

            File dir = new File(uploadDir);
            if (!dir.exists()) {
                dir.mkdirs();
            }

            File file = new File(dir, fileName);
            try (var input = filePart.getInputStream()) {
                Files.copy(input, file.toPath(), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }

            return fileName;
        } catch (IOException e) {
            e.printStackTrace();
            return null;
        }
    }

    private Book createBookFromRequest(HttpServletRequest request) {
        Book book = new Book();
        book.setTitle(request.getParameter("title"));
        book.setAuthor(request.getParameter("author"));
        book.setPublisher(request.getParameter("publisher"));
        book.setIsbn(request.getParameter("isbn"));
        if (request.getParameter("categoryId") != null) {
            book.setCategoryId(Integer.parseInt(request.getParameter("categoryId")));
        }
        book.setDescription(request.getParameter("description"));
        if (request.getParameter("quantity") != null && !request.getParameter("quantity").isEmpty()) {
            book.setQuantity(Integer.parseInt(request.getParameter("quantity")));
        }
        if (request.getParameter("publishedYear") != null && !request.getParameter("publishedYear").isEmpty()) {
            book.setPublishedYear(Integer.parseInt(request.getParameter("publishedYear")));
        }
        return book;
    }
}