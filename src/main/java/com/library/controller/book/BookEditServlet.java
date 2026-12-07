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
import java.util.Optional;
import java.util.UUID;

@WebServlet("/book/edit")
@MultipartConfig(
        fileSizeThreshold = 1024 * 1024, // 1 MB
        maxFileSize = 1024 * 1024 * 10,  // 10 MB
        maxRequestSize = 1024 * 1024 * 15 // 15 MB
)
public class BookEditServlet extends HttpServlet {
    private final BookService bookService = new BookService();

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
                response.sendRedirect(request.getContextPath() + "/book/list");
                return;
            }

            List<Category> categories = bookService.getAllCategories();

            request.setAttribute("book", bookOpt.get());
            request.setAttribute("categories", categories);
            request.setAttribute("isEdit", true);

            request.getRequestDispatcher("/WEB-INF/views/book/form.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendRedirect(request.getContextPath() + "/book/list");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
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
                response.sendRedirect(request.getContextPath() + "/book/list");
                return;
            }

            Book book = bookOpt.get();

            // Cập nhật thông tin từ form
            book.setTitle(request.getParameter("title"));
            book.setAuthor(request.getParameter("author"));
            book.setPublisher(request.getParameter("publisher"));
            book.setIsbn(request.getParameter("isbn"));
            book.setCategoryId(Integer.parseInt(request.getParameter("categoryId")));
            book.setDescription(request.getParameter("description"));
            book.setPublishedYear(Integer.parseInt(request.getParameter("publishedYear")));

            // Cập nhật số lượng
            int newQuantity = Integer.parseInt(request.getParameter("quantity"));
            int oldQuantity = book.getQuantity();
            int oldAvailable = book.getAvailableQuantity();

            book.setQuantity(newQuantity);

            // Điều chỉnh available quantity
            int quantityDiff = newQuantity - oldQuantity;
            book.setAvailableQuantity(oldAvailable + quantityDiff);

            // Xử lý upload ảnh mới
            Part filePart = request.getPart("coverImage");
            if (filePart != null && filePart.getSize() > 0) {
                String fileName = saveUploadedFile(filePart, request);
                if (fileName != null) {
                    // Xóa ảnh cũ nếu có
                    if (book.getCoverImage() != null && !book.getCoverImage().isEmpty()) {
                        deleteOldImage(book.getCoverImage(), request);
                    }
                    book.setCoverImage(fileName);
                }
            }

            // Cập nhật sách
            if (bookService.updateBook(book)) {
                request.getSession().setAttribute("successMessage", "Cập nhật sách thành công!");
                response.sendRedirect(request.getContextPath() + "/book/detail?id=" + bookId);
            } else {
                request.setAttribute("error", "Không thể cập nhật sách. Vui lòng thử lại.");
                request.setAttribute("book", book);
                request.setAttribute("categories", bookService.getAllCategories());
                request.setAttribute("isEdit", true);
                request.getRequestDispatcher("/WEB-INF/views/book/form.jsp").forward(request, response);
            }

        } catch (Exception e) {
            request.setAttribute("error", "Lỗi khi cập nhật sách: " + e.getMessage());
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

    private void deleteOldImage(String fileName, HttpServletRequest request) {
        try {
            String uploadDir = request.getServletContext().getRealPath("/uploads/books");
            File oldFile = new File(uploadDir, fileName);
            if (oldFile.exists()) {
                oldFile.delete();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}