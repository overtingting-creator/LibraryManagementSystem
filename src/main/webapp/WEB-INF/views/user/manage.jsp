<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Quản lý người dùng - Thư viện</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <h2 class="mb-4">Quản lý người dùng</h2>

        <c:if test="${not empty sessionScope.successMessage}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                ${sessionScope.successMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="successMessage" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${sessionScope.errorMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="errorMessage" scope="session"/>
        </c:if>

        <!-- Search -->
        <div class="row mb-4">
            <div class="col-md-6">
                <form action="${pageContext.request.contextPath}/user/manage" method="GET" class="d-flex">
                    <input type="text" name="keyword" class="form-control me-2"
                           placeholder="Tìm kiếm theo tên, username, email..." value="${keyword}">
                    <button type="submit" class="btn btn-primary">
                        <i class="fas fa-search"></i>
                    </button>
                </form>
            </div>
            <div class="col-md-6 text-end">
                <span class="text-muted">Tổng số: ${totalUsers} người dùng</span>
            </div>
        </div>

        <!-- Users Table -->
        <div class="table-responsive">
            <table class="table table-hover">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Họ tên</th>
                        <th>Email</th>
                        <th>Role</th>
                        <th>Trạng thái</th>
                        <th>Ngày tạo</th>
                        <th>Thao tác</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach items="${users}" var="user">
                        <tr>
                            <td>${user.id}</td>
                            <td>${user.username}</td>
                            <td>${user.fullName}</td>
                            <td>${user.email}</td>
                            <td>
                                <form action="${pageContext.request.contextPath}/user/manage" method="POST"
                                      style="display: inline;">
                                    <input type="hidden" name="action" value="changeRole">
                                    <input type="hidden" name="userId" value="${user.id}">
                                    <select name="role" class="form-select form-select-sm"
                                            onchange="this.form.submit()">
                                        <option value="MEMBER" ${user.role == 'MEMBER' ? 'selected' : ''}>MEMBER</option>
                                        <option value="LIBRARIAN" ${user.role == 'LIBRARIAN' ? 'selected' : ''}>LIBRARIAN</option>
                                        <option value="ADMIN" ${user.role == 'ADMIN' ? 'selected' : ''}>ADMIN</option>
                                    </select>
                                </form>
                            </td>
                            <td>
                                <form action="${pageContext.request.contextPath}/user/manage" method="POST"
                                      style="display: inline;">
                                    <input type="hidden" name="action" value="changeStatus">
                                    <input type="hidden" name="userId" value="${user.id}">
                                    <select name="status" class="form-select form-select-sm"
                                            onchange="this.form.submit()">
                                        <option value="ACTIVE" ${user.status == 'ACTIVE' ? 'selected' : ''}>ACTIVE</option>
                                        <option value="INACTIVE" ${user.status == 'INACTIVE' ? 'selected' : ''}>INACTIVE</option>
                                        <option value="BANNED" ${user.status == 'BANNED' ? 'selected' : ''}>BANNED</option>
                                    </select>
                                </form>
                            </td>
                            <td>${user.createdAt}</td>
                            <td>
                                <form action="${pageContext.request.contextPath}/user/manage" method="POST"
                                      style="display: inline;"
                                      onsubmit="return confirm('Bạn có chắc muốn xóa người dùng này?');">
                                    <input type="hidden" name="action" value="delete">
                                    <input type="hidden" name="userId" value="${user.id}">
                                    <button type="submit" class="btn btn-sm btn-danger">
                                        <i class="fas fa-trash"></i>
                                    </button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>

        <!-- Pagination -->
        <c:if test="${totalPages > 1}">
            <nav aria-label="Page navigation">
                <ul class="pagination justify-content-center">
                    <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                        <a class="page-link" href="${pageContext.request.contextPath}/user/manage?page=${currentPage - 1}&keyword=${keyword}">
                            Trước
                        </a>
                    </li>

                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <li class="page-item ${currentPage == i ? 'active' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/user/manage?page=${i}&keyword=${keyword}">
                                ${i}
                            </a>
                        </li>
                    </c:forEach>

                    <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                        <a class="page-link" href="${pageContext.request.contextPath}/user/manage?page=${currentPage + 1}&keyword=${keyword}">
                            Sau
                        </a>
                    </li>
                </ul>
            </nav>
        </c:if>
    </div>

    <%@ include file="../common/footer.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>