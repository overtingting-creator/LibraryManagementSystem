<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<%-- Sidebar chỉ hiển thị cho admin/librarian --%>
<c:if test="${not empty sessionScope.user && sessionScope.user.isLibrarian()}">
    <div class="sidebar bg-light border-end" id="sidebar">
        <div class="p-3">
            <h6 class="text-muted text-uppercase fw-bold" style="font-size: 0.8rem;">
                <i class="fas fa-tachometer-alt me-2"></i>
                Quản lý hệ thống
            </h6>
            <hr>

            <ul class="nav flex-column">
                <!-- Dashboard -->
                <li class="nav-item mb-1">
                    <a class="nav-link sidebar-link ${pageContext.request.servletPath == '/admin/dashboard' ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/admin/dashboard">
                        <i class="fas fa-chart-bar me-2"></i>
                        Dashboard
                    </a>
                </li>

                <!-- Quản lý sách -->
                <li class="nav-item mb-1">
                    <a class="nav-link sidebar-link ${pageContext.request.servletPath == '/book/list' ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/book/list">
                        <i class="fas fa-book me-2"></i>
                        Danh sách sách
                    </a>
                </li>

                <!-- Thêm sách -->
                <li class="nav-item mb-1">
                    <a class="nav-link sidebar-link ${pageContext.request.servletPath == '/book/add' ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/book/add">
                        <i class="fas fa-plus-circle me-2"></i>
                        Thêm sách mới
                    </a>
                </li>

                <!-- Quản lý mượn trả -->
                <li class="nav-item mb-1">
                    <a class="nav-link sidebar-link ${pageContext.request.servletPath.startsWith('/borrow') ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/borrow/manage">
                        <i class="fas fa-exchange-alt me-2"></i>
                        Quản lý mượn trả
                    </a>
                </li>

                <%-- Menu riêng cho admin --%>
                <c:if test="${sessionScope.user.isAdmin()}">
                    <!-- Quản lý người dùng -->
                    <li class="nav-item mb-1">
                        <a class="nav-link sidebar-link ${pageContext.request.servletPath == '/user/manage' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/user/manage">
                            <i class="fas fa-users me-2"></i>
                            Quản lý người dùng
                        </a>
                    </li>

                    <!-- Quản lý thể loại -->
                    <li class="nav-item mb-1">
                        <a class="nav-link sidebar-link ${pageContext.request.servletPath == '/category/manage' ? 'active' : ''}"
                           href="${pageContext.request.contextPath}/category/manage">
                            <i class="fas fa-tags me-2"></i>
                            Quản lý thể loại
                        </a>
                    </li>
                </c:if>

                <!-- Báo cáo thống kê -->
                <li class="nav-item mb-1">
                    <a class="nav-link sidebar-link ${pageContext.request.servletPath == '/report/statistics' ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/report/statistics">
                        <i class="fas fa-file-alt me-2"></i>
                        Báo cáo thống kê
                    </a>
                </li>
            </ul>

            <hr>

            <h6 class="text-muted text-uppercase fw-bold" style="font-size: 0.8rem;">
                <i class="fas fa-user me-2"></i>
                Tài khoản
            </h6>

            <ul class="nav flex-column">
                <li class="nav-item mb-1">
                    <a class="nav-link sidebar-link ${pageContext.request.servletPath == '/user/profile' ? 'active' : ''}"
                       href="${pageContext.request.contextPath}/user/profile">
                        <i class="fas fa-id-card me-2"></i>
                        Hồ sơ cá nhân
                    </a>
                </li>
                <li class="nav-item">
                    <a class="nav-link sidebar-link text-danger"
                       href="${pageContext.request.contextPath}/logout">
                        <i class="fas fa-sign-out-alt me-2"></i>
                        Đăng xuất
                    </a>
                </li>
            </ul>
        </div>
    </div>
</c:if>