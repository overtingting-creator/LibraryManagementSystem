<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Lịch sử mượn sách - Thư viện</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <h2 class="mb-4">Lịch sử mượn sách</h2>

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

        <!-- Active Borrows -->
        <h4 class="mb-3">Sách đang mượn</h4>
        <c:choose>
            <c:when test="${not empty activeBorrows}">
                <div class="table-responsive">
                    <table class="table table-hover">
                        <thead>
                            <tr>
                                <th>Sách</th>
                                <th>Ngày mượn</th>
                                <th>Hạn trả</th>
                                <th>Trạng thái</th>
                                <th>Thao tác</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${activeBorrows}" var="record">
                                <tr>
                                    <td>${record.bookTitle}</td>
                                    <td><fmt:formatDate value="${record.borrowDate}" pattern="dd/MM/yyyy"/></td>
                                    <td><fmt:formatDate value="${record.dueDate}" pattern="dd/MM/yyyy"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${record.status == 'OVERDUE'}">
                                                <span class="badge bg-danger">Quá hạn ${record.daysOverdue} ngày</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="badge bg-success">Đang mượn</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <form action="${pageContext.request.contextPath}/borrow/return"
                                              method="POST" style="display: inline;">
                                            <input type="hidden" name="recordId" value="${record.id}">
                                            <button type="submit" class="btn btn-sm btn-primary">
                                                <i class="fas fa-undo"></i> Trả sách
                                            </button>
                                        </form>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <p class="text-muted">Bạn không có sách đang mượn.</p>
            </c:otherwise>
        </c:choose>

        <!-- Borrow History -->
        <h4 class="mb-3 mt-5">Tất cả lịch sử</h4>
        <c:choose>
            <c:when test="${not empty borrowHistory}">
                <div class="table-responsive">
                    <table class="table table-hover">
                        <thead>
                            <tr>
                                <th>Sách</th>
                                <th>Ngày mượn</th>
                                <th>Hạn trả</th>
                                <th>Ngày trả</th>
                                <th>Trạng thái</th>
                                <th>Phí phạt</th>
                            </tr>
                        </thead>
                        <tbody>
                            <c:forEach items="${borrowHistory}" var="record">
                                <tr>
                                    <td>${record.bookTitle}</td>
                                    <td><fmt:formatDate value="${record.borrowDate}" pattern="dd/MM/yyyy"/></td>
                                    <td><fmt:formatDate value="${record.dueDate}" pattern="dd/MM/yyyy"/></td>
                                    <td>
                                        <c:if test="${not empty record.returnDate}">
                                            <fmt:formatDate value="${record.returnDate}" pattern="dd/MM/yyyy"/>
                                        </c:if>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${record.status == 'RETURNED'}">
                                                <span class="badge bg-secondary">Đã trả</span>
                                            </c:when>
                                            <c:when test="${record.status == 'BORROWED'}">
                                                <span class="badge bg-success">Đang mượn</span>
                                            </c:when>
                                            <c:when test="${record.status == 'OVERDUE'}">
                                                <span class="badge bg-danger">Quá hạn</span>
                                            </c:when>
                                            <c:when test="${record.status == 'LOST'}">
                                                <span class="badge bg-dark">Đã mất</span>
                                            </c:when>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:if test="${record.fineAmount > 0}">
                                            <span class="text-danger">
                                                <fmt:formatNumber value="${record.fineAmount}" type="currency" currencySymbol="₫"/>
                                            </span>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:when>
            <c:otherwise>
                <p class="text-muted">Bạn chưa có lịch sử mượn sách.</p>
            </c:otherwise>
        </c:choose>
    </div>

    <%@ include file="../common/footer.jsp" %>
    <%@ include file="../ai/chatbot-widget.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>