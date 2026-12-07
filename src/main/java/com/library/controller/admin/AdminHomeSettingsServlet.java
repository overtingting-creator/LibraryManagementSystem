package com.library.controller.admin;

import com.library.model.HomeConfig;
import com.library.model.HomeConfig.SlideItem;
import com.library.model.User;
import com.library.service.HomeConfigService;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;

@WebServlet("/admin/home-settings")
public class AdminHomeSettingsServlet extends HttpServlet {
    private static final Logger logger = LoggerFactory.getLogger(AdminHomeSettingsServlet.class);
    private final HomeConfigService homeConfigService = new HomeConfigService();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Kiểm tra quyền Admin
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        HomeConfig config = homeConfigService.getHomeConfig();
        request.setAttribute("config", config);
        request.getRequestDispatcher("/WEB-INF/views/admin/home-settings.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("user") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        User user = (User) session.getAttribute("user");
        if (!user.isAdmin()) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Access denied");
            return;
        }

        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");

        try {
            if ("updatePopup".equals(action)) {
                boolean enabled = "on".equals(request.getParameter("popupEnabled")) || "true".equals(request.getParameter("popupEnabled"));
                int delay = 2;
                try {
                    delay = Integer.parseInt(request.getParameter("popupDelay"));
                } catch (Exception ignored) {}

                String title = request.getParameter("popupTitle");
                String message = request.getParameter("popupMessage");
                String badge = request.getParameter("popupBadge");
                String buttonText = request.getParameter("popupButtonText");
                String buttonUrl = request.getParameter("popupButtonUrl");

                homeConfigService.updatePopup(enabled, delay, title, message, badge, buttonText, buttonUrl);
                session.setAttribute("successMessage", "Cập nhật cấu hình Popup thông báo thành công!");

            } else if ("saveSlide".equals(action)) {
                String id = request.getParameter("slideId");
                String title = request.getParameter("slideTitle");
                String subtitle = request.getParameter("slideSubtitle");
                String description = request.getParameter("slideDescription");
                String buttonText = request.getParameter("slideButtonText");
                String buttonUrl = request.getParameter("slideButtonUrl");
                String badge = request.getParameter("slideBadge");
                String gradient = request.getParameter("slideGradient");
                String icon = request.getParameter("slideIcon");
                boolean active = "on".equals(request.getParameter("slideActive")) || "true".equals(request.getParameter("slideActive"));

                if (gradient == null || gradient.trim().isEmpty()) {
                    gradient = "linear-gradient(135deg, #1e3c72 0%, #2a5298 100%)";
                }
                if (icon == null || icon.trim().isEmpty()) {
                    icon = "fas fa-book";
                }

                SlideItem slide = new SlideItem(id, title, subtitle, description, buttonText, buttonUrl, badge, gradient, icon);
                slide.setActive(active);

                homeConfigService.saveSlide(slide);
                session.setAttribute("successMessage", "Lưu thông tin Slide thành công!");

            } else if ("deleteSlide".equals(action)) {
                String slideId = request.getParameter("slideId");
                if (slideId != null) {
                    homeConfigService.deleteSlide(slideId);
                    session.setAttribute("successMessage", "Đã xóa slide thành công!");
                }

            } else if ("toggleSlide".equals(action)) {
                String slideId = request.getParameter("slideId");
                if (slideId != null) {
                    homeConfigService.toggleSlideActive(slideId);
                    session.setAttribute("successMessage", "Cập nhật trạng thái hiển thị slide thành công!");
                }
            }
        } catch (Exception e) {
            logger.error("Error updating home settings", e);
            session.setAttribute("errorMessage", "Có lỗi xảy ra: " + e.getMessage());
        }

        response.sendRedirect(request.getContextPath() + "/admin/home-settings");
    }
}
