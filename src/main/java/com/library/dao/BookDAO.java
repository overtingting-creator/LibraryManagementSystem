package com.library.dao;

import com.library.model.Book;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BookDAO extends BaseDAO {

    private static final String SELECT_BASE =
            "SELECT b.*, c.name as category_name, " +
                    "COALESCE(AVG(r.rating), 0) as avg_rating, " +
                    "COUNT(r.id) as review_count " +
                    "FROM books b " +
                    "LEFT JOIN categories c ON b.category_id = c.id " +
                    "LEFT JOIN reviews r ON b.id = r.book_id ";

    private static final String SELECT_BY_ID =
            SELECT_BASE + "WHERE b.id = ? GROUP BY b.id";

    private static final String SELECT_ALL =
            SELECT_BASE + "GROUP BY b.id ORDER BY b.created_at DESC";

    private static final String INSERT_BOOK =
            "INSERT INTO books (title, author, publisher, isbn, category_id, description, " +
                    "quantity, available_quantity, cover_image, published_year) " +
                    "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

    private static final String UPDATE_BOOK =
            "UPDATE books SET title = ?, author = ?, publisher = ?, isbn = ?, " +
                    "category_id = ?, description = ?, quantity = ?, available_quantity = ?, " +
                    "cover_image = ?, published_year = ? WHERE id = ?";

    private static final String DELETE_BOOK =
            "DELETE FROM books WHERE id = ?";

    public Optional<Book> findById(int id) throws SQLException {
        return Optional.ofNullable(executeQuerySingle(SELECT_BY_ID, this::mapBook, id));
    }

    public List<Book> findAll() throws SQLException {
        return executeQuery(SELECT_ALL, this::mapBook);
    }

    public List<Book> findAllPaginated(int page, int pageSize) throws SQLException {
        String sql = SELECT_BASE + "GROUP BY b.id ORDER BY b.created_at DESC LIMIT ? OFFSET ?";
        int offset = (page - 1) * pageSize;
        return executeQuery(sql, this::mapBook, pageSize, offset);
    }

    public List<Book> findFeaturedBooks(int limit) throws SQLException {
        String sql = SELECT_BASE + "GROUP BY b.id ORDER BY avg_rating DESC, review_count DESC, b.created_at DESC LIMIT ?";
        return executeQuery(sql, this::mapBook, limit);
    }

    public List<Book> findTopBorrowedBooks(String period, int limit) throws SQLException {
        String dateFilter = "";
        if ("week".equalsIgnoreCase(period)) {
            dateFilter = "AND br.borrow_date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) ";
        } else if ("month".equalsIgnoreCase(period)) {
            dateFilter = "AND br.borrow_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) ";
        } else if ("year".equalsIgnoreCase(period)) {
            dateFilter = "AND br.borrow_date >= DATE_SUB(CURDATE(), INTERVAL 365 DAY) ";
        }

        String sql = "SELECT b.*, c.name as category_name, " +
                "COALESCE(AVG(r.rating), 0) as avg_rating, " +
                "COUNT(DISTINCT r.id) as review_count, " +
                "COUNT(br.id) as borrow_count " +
                "FROM books b " +
                "LEFT JOIN categories c ON b.category_id = c.id " +
                "LEFT JOIN reviews r ON b.id = r.book_id " +
                "LEFT JOIN borrow_records br ON b.id = br.book_id " + dateFilter +
                "GROUP BY b.id " +
                "ORDER BY borrow_count DESC, avg_rating DESC, b.created_at DESC " +
                "LIMIT ?";
        return executeQuery(sql, this::mapBook, limit);
    }

    public List<Book> findTopSellingBooks(String period, int limit) throws SQLException {
        // Mô phỏng chỉ số bán chạy dựa trên độ phổ biến, lượt đánh giá và số lượng sách được phân phối
        int weight = 1;
        if ("week".equalsIgnoreCase(period)) {
            weight = 3;
        } else if ("month".equalsIgnoreCase(period)) {
            weight = 12;
        } else if ("year".equalsIgnoreCase(period)) {
            weight = 50;
        }

        String sql = "SELECT b.*, c.name as category_name, " +
                "COALESCE(AVG(r.rating), 0) as avg_rating, " +
                "COUNT(DISTINCT r.id) as review_count, " +
                "(b.quantity * " + weight + " + COUNT(DISTINCT r.id) * 5) as sales_count " +
                "FROM books b " +
                "LEFT JOIN categories c ON b.category_id = c.id " +
                "LEFT JOIN reviews r ON b.id = r.book_id " +
                "GROUP BY b.id " +
                "ORDER BY sales_count DESC, avg_rating DESC, b.created_at DESC " +
                "LIMIT ?";
        return executeQuery(sql, this::mapBook, limit);
    }

    public List<Book> searchBooks(String keyword, int limit) throws SQLException {
        String sql = SELECT_BASE +
                "WHERE b.title LIKE ? OR b.author LIKE ? OR b.description LIKE ? " +
                "GROUP BY b.id ORDER BY b.title LIMIT ?";
        String searchPattern = "%" + keyword + "%";
        return executeQuery(sql, this::mapBook, searchPattern, searchPattern, searchPattern, limit);
    }

    public List<Book> searchBooksFullText(String keyword, int page, int pageSize) throws SQLException {
        String sql = SELECT_BASE +
                "WHERE MATCH(b.title, b.author, b.description) AGAINST (? IN NATURAL LANGUAGE MODE) " +
                "GROUP BY b.id LIMIT ? OFFSET ?";
        int offset = (page - 1) * pageSize;
        return executeQuery(sql, this::mapBook, keyword, pageSize, offset);
    }

    public List<Book> findByCategory(int categoryId, int page, int pageSize) throws SQLException {
        String sql = SELECT_BASE +
                "WHERE b.category_id = ? GROUP BY b.id LIMIT ? OFFSET ?";
        int offset = (page - 1) * pageSize;
        return executeQuery(sql, this::mapBook, categoryId, pageSize, offset);
    }

    public List<Book> findAvailableBooks() throws SQLException {
        String sql = SELECT_BASE +
                "WHERE b.available_quantity > 0 GROUP BY b.id ORDER BY b.title";
        return executeQuery(sql, this::mapBook);
    }

    public int countBooks() throws SQLException {
        String sql = "SELECT COUNT(*) FROM books";
        List<Integer> results = executeQuery(sql, rs -> rs.getInt(1));
        return results.isEmpty() ? 0 : results.get(0);
    }

    public int countSearchResults(String keyword) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE title LIKE ? OR author LIKE ?";
        String searchPattern = "%" + keyword + "%";
        List<Integer> results = executeQuery(sql, rs -> rs.getInt(1), searchPattern, searchPattern);
        return results.isEmpty() ? 0 : results.get(0);
    }

    public int countByCategory(int categoryId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM books WHERE category_id = ?";
        List<Integer> results = executeQuery(sql, rs -> rs.getInt(1), categoryId);
        return results.isEmpty() ? 0 : results.get(0);
    }

    public int create(Book book) throws SQLException {
        Integer id = executeInsert(INSERT_BOOK,
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getIsbn(),
                book.getCategoryId(),
                book.getDescription(),
                book.getQuantity(),
                book.getAvailableQuantity(),
                book.getCoverImage(),
                book.getPublishedYear()
        );

        if (id != null) {
            book.setId(id);
            return id;
        }
        return -1;
    }

    public boolean update(Book book) throws SQLException {
        int rowsAffected = executeUpdate(UPDATE_BOOK,
                book.getTitle(),
                book.getAuthor(),
                book.getPublisher(),
                book.getIsbn(),
                book.getCategoryId(),
                book.getDescription(),
                book.getQuantity(),
                book.getAvailableQuantity(),
                book.getCoverImage(),
                book.getPublishedYear(),
                book.getId()
        );
        return rowsAffected > 0;
    }

    public boolean delete(int id) throws SQLException {
        int rowsAffected = executeUpdate(DELETE_BOOK, id);
        return rowsAffected > 0;
    }

    public boolean updateAvailableQuantity(int bookId, int newQuantity) throws SQLException {
        String sql = "UPDATE books SET available_quantity = ? WHERE id = ?";
        int rowsAffected = executeUpdate(sql, newQuantity, bookId);
        return rowsAffected > 0;
    }

    public boolean incrementAvailableQuantity(int bookId) throws SQLException {
        String sql = "UPDATE books SET available_quantity = available_quantity + 1 WHERE id = ?";
        int rowsAffected = executeUpdate(sql, bookId);
        return rowsAffected > 0;
    }

    public boolean decrementAvailableQuantity(int bookId) throws SQLException {
        String sql = "UPDATE books SET available_quantity = available_quantity - 1 " +
                "WHERE id = ? AND available_quantity > 0";
        int rowsAffected = executeUpdate(sql, bookId);
        return rowsAffected > 0;
    }

    private Book mapBook(ResultSet rs) throws SQLException {
        Book book = new Book();
        book.setId(rs.getInt("id"));
        book.setTitle(rs.getString("title"));
        book.setAuthor(rs.getString("author"));
        book.setPublisher(rs.getString("publisher"));
        book.setIsbn(rs.getString("isbn"));
        book.setCategoryId(rs.getInt("category_id"));
        book.setDescription(rs.getString("description"));
        book.setQuantity(rs.getInt("quantity"));
        book.setAvailableQuantity(rs.getInt("available_quantity"));
        book.setCoverImage(rs.getString("cover_image"));
        book.setPublishedYear(rs.getInt("published_year"));
        book.setCreatedAt(rs.getTimestamp("created_at"));
        book.setUpdatedAt(rs.getTimestamp("updated_at"));

        // Additional fields from JOIN
        try {
            book.setCategoryName(rs.getString("category_name"));
        } catch (SQLException e) {
            // Column not in result set
        }

        try {
            book.setAverageRating(rs.getDouble("avg_rating"));
        } catch (SQLException e) {
            // Column not in result set
        }

        try {
            book.setReviewCount(rs.getInt("review_count"));
        } catch (SQLException e) {
            // Column not in result set
        }

        try {
            book.setBorrowCount(rs.getInt("borrow_count"));
        } catch (SQLException e) {
            // Column not in result set
        }

        try {
            book.setSalesCount(rs.getInt("sales_count"));
        } catch (SQLException e) {
            // Column not in result set
        }

        return book;
    }
}