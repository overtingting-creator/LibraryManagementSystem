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
import java.util.List;

@WebServlet("/borrow/history")
public class BorrowHistoryServlet extends HttpServlet {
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

        // Lấy lịch sử mượn sách
        List<BorrowRecord> borrowHistory = borrowService.getUserBorrowHistory(user.getId());
        List<BorrowRecord> activeBorrows = borrowService.getUserActiveBorrows(user.getId());

        request.setAttribute("borrowHistory", borrowHistory);
        request.setAttribute("activeBorrows", activeBorrows);

        request.getRequestDispatcher("/WEB-INF/views/borrow/history.jsp").forward(request, response);
    }
}