package com.library.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class BorrowRecord {
    private int id;
    private int userId;
    private String userName;
    private int bookId;
    private String bookTitle;
    private LocalDate borrowDate;
    private LocalDate dueDate;
    private LocalDate returnDate;
    private Status status;
    private BigDecimal fineAmount;
    private String notes;
    private Timestamp createdAt;

    public enum Status {
        BORROWED, RETURNED, OVERDUE, LOST
    }

    // Constructors
    public BorrowRecord() {}

    public BorrowRecord(int userId, int bookId, LocalDate borrowDate, LocalDate dueDate) {
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.status = Status.BORROWED;
        this.fineAmount = BigDecimal.ZERO;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getUserName() { return userName; }
    public void setUserName(String userName) { this.userName = userName; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }

    public LocalDate getBorrowDate() { return borrowDate; }
    public void setBorrowDate(LocalDate borrowDate) { this.borrowDate = borrowDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnDate() { return returnDate; }
    public void setReturnDate(LocalDate returnDate) { this.returnDate = returnDate; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public BigDecimal getFineAmount() { return fineAmount; }
    public void setFineAmount(BigDecimal fineAmount) { this.fineAmount = fineAmount; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    // Helper methods
    public boolean isOverdue() {
        return returnDate == null && LocalDate.now().isAfter(dueDate);
    }

    // THÊM PHƯƠNG THỨC NÀY
    public long getDaysOverdue() {
        if (returnDate != null) {
            return ChronoUnit.DAYS.between(dueDate, returnDate);
        }
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }

    public void calculateFine(BigDecimal finePerDay) {
        if (isOverdue()) {
            long daysOverdue = getDaysOverdue();
            this.fineAmount = finePerDay.multiply(BigDecimal.valueOf(daysOverdue));
        }
    }

    @Override
    public String toString() {
        return "BorrowRecord{" +
                "id=" + id +
                ", userId=" + userId +
                ", bookId=" + bookId +
                ", status=" + status +
                ", fineAmount=" + fineAmount +
                '}';
    }
}