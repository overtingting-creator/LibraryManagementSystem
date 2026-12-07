package com.library.controller.borrow;

import com.library.model.BorrowRecord;
import com.library.model.User;
import com.library.service.BorrowService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@WebServlet("/borrow/fines")
public class FineServlet extends HttpServlet {
    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");

        // Lấy tất cả lịch sử mượn
        List<BorrowRecord> borrowHistory = borrowService.getUserBorrowHistory(user.getId());

        // Tính tổng phí phạt
        BigDecimal totalFines = BigDecimal.ZERO;
        for (BorrowRecord record : borrowHistory) {
            if (record.getFineAmount() != null) {
                totalFines = totalFines.add(record.getFineAmount());
            }
        }

        request.setAttribute("borrowHistory", borrowHistory);
        request.setAttribute("totalFines", totalFines);

        request.getRequestDispatcher("/WEB-INF/views/borrow/fines.jsp").forward(request, response);
    }
}