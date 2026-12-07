package com.library.controller.borrow;

import com.library.model.User;
import com.library.service.BorrowService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/borrow/return")
public class ReturnBookServlet extends HttpServlet {
    private final BorrowService borrowService = new BorrowService();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        String recordIdParam = request.getParameter("recordId");

        if (recordIdParam == null || recordIdParam.isEmpty()) {
            response.sendRedirect(request.getContextPath() + "/borrow/history");
            return;
        }

        int recordId = Integer.parseInt(recordIdParam);

        BorrowService.ReturnResult result = borrowService.returnBook(recordId, user.getId());

        if (result.isSuccess()) {
            session.setAttribute("successMessage", "Trả sách thành công!");
            if (result.getFineAmount() != null && result.getFineAmount().doubleValue() > 0) {
                session.setAttribute("warningMessage",
                        "Bạn cần thanh toán phí trễ hạn: " + result.getFineAmount() + " VNĐ");
            }
        } else {
            session.setAttribute("errorMessage", result.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/borrow/history");
    }
}