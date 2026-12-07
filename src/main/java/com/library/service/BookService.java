package com.library.service;

import com.library.dao.BookDAO;
import com.library.dao.CategoryDAO;
import com.library.model.Book;
import com.library.model.Category;
import com.library.util.PaginationUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class BookService {
    private static final Logger logger = LoggerFactory.getLogger(BookService.class);
    private final BookDAO bookDAO;
    private final CategoryDAO categoryDAO;

    public BookService() {
        this.bookDAO = new BookDAO();
        this.categoryDAO = new CategoryDAO();
    }

    /**
     * Get book by ID
     */
    public Optional<Book> getBookById(int id) {
        try {
            return bookDAO.findById(id);
        } catch (SQLException e) {
            logger.error("Error getting book by ID: " + id, e);
            return Optional.empty();
        }
    }

    /**
     * Get all books with pagination
     */
    public PaginationUtil.PaginatedResult<Book> getAllBooks(int page, int pageSize) {
        try {
            List<Book> books = bookDAO.findAllPaginated(page, pageSize);
            int totalBooks = bookDAO.countBooks();
            int totalPages = (int) Math.ceil((double) totalBooks / pageSize);

            return new PaginationUtil.PaginatedResult<>(books, page, pageSize, totalBooks, totalPages);
        } catch (SQLException e) {
            logger.error("Error getting all books", e);
            return new PaginationUtil.PaginatedResult<>(List.of(), page, pageSize, 0, 0);
        }
    }

    /**
     * Search books with keyword
     */
    public PaginationUtil.PaginatedResult<Book> searchBooks(String keyword, int page, int pageSize) {
        try {
            List<Book> books;
            int totalBooks;

            if (keyword != null && !keyword.trim().isEmpty()) {
                books = bookDAO.searchBooksFullText(keyword, page, pageSize);
                totalBooks = bookDAO.countSearchResults(keyword);
            } else {
                books = bookDAO.findAllPaginated(page, pageSize);
                totalBooks = bookDAO.countBooks();
            }

            int totalPages = (int) Math.ceil((double) totalBooks / pageSize);
            return new PaginationUtil.PaginatedResult<>(books, page, pageSize, totalBooks, totalPages);

        } catch (SQLException e) {
            logger.error("Error searching books with keyword: " + keyword, e);
            return new PaginationUtil.PaginatedResult<>(List.of(), page, pageSize, 0, 0);
        }
    }

    /**
     * Get books by category
     */
    public PaginationUtil.PaginatedResult<Book> getBooksByCategory(int categoryId, int page, int pageSize) {
        try {
            List<Book> books = bookDAO.findByCategory(categoryId, page, pageSize);
            int totalBooks = bookDAO.countByCategory(categoryId);
            int totalPages = (int) Math.ceil((double) totalBooks / pageSize);

            return new PaginationUtil.PaginatedResult<>(books, page, pageSize, totalBooks, totalPages);
        } catch (SQLException e) {
            logger.error("Error getting books by category: " + categoryId, e);
            return new PaginationUtil.PaginatedResult<>(List.of(), page, pageSize, 0, 0);
        }
    }

    /**
     * Create new book
     */
    public boolean createBook(Book book) {
        try {
            // Validate book data
            if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
                return false;
            }

            if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
                return false;
            }

            if (book.getQuantity() < 0) {
                return false;
            }

            // Set available quantity equal to total quantity for new books
            book.setAvailableQuantity(book.getQuantity());

            return bookDAO.create(book) > 0;

        } catch (SQLException e) {
            logger.error("Error creating book", e);
            return false;
        }
    }

    /**
     * Update book
     */
    public boolean updateBook(Book book) {
        try {
            if (book.getId() <= 0) {
                return false;
            }

            // Validate book data
            if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
                return false;
            }

            return bookDAO.update(book);

        } catch (SQLException e) {
            logger.error("Error updating book: " + book.getId(), e);
            return false;
        }
    }

    /**
     * Delete book
     */
    public boolean deleteBook(int bookId) {
        try {
            return bookDAO.delete(bookId);
        } catch (SQLException e) {
            logger.error("Error deleting book: " + bookId, e);
            return false;
        }
    }

    /**
     * Get all categories
     */
    public List<Category> getAllCategories() {
        try {
            return categoryDAO.findAll();
        } catch (SQLException e) {
            logger.error("Error getting all categories", e);
            return List.of();
        }
    }

    /**
     * Get available books for borrowing
     */
    public List<Book> getAvailableBooks() {
        try {
            return bookDAO.findAvailableBooks();
        } catch (SQLException e) {
            logger.error("Error getting available books", e);
            return List.of();
        }
    }
}