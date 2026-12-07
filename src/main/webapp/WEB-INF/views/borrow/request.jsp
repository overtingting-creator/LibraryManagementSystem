<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mượn sách - Thư viện</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <div class="row justify-content-center">
            <div class="col-md-8">
                <div class="card">
                    <div class="card-header">
                        <h4 class="mb-0">Xác nhận mượn sách</h4>
                    </div>
                    <div class="card-body">
                        <c:if test="${not empty error}">
                            <div class="alert alert-danger">${error}</div>
                        </c:if>

                        <c:if test="${not empty book}">
                            <div class="row mb-4">
                                <div class="col-md-3">
                                    <c:choose>
                                        <c:when test="${not empty book.coverImage}">
                                            <img src="${pageContext.request.contextPath}/uploads/books/${book.coverImage}"
                                                 alt="${book.title}" class="img-fluid">
                                        </c:when>
                                        <c:otherwise>
                                            <i class="fas fa-book fa-5x text-secondary"></i>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                                <div class="col-md-9">
                                    <h5>${book.title}</h5>
                                    <p class="text-muted">${book.author}</p>
                                    <p>Số lượng còn: <strong>${book.availableQuantity}</strong></p>
                                </div>
                            </div>

                            <form action="${pageContext.request.contextPath}/borrow/request" method="POST">
                                <input type="hidden" name="bookId" value="${book.id}">

                                <div class="alert alert-info">
                                    <h6>Thông tin mượn sách:</h6>
                                    <ul>
                                        <li>Thời gian mượn: 14 ngày</li>
                                        <li>Phí trễ hạn: 5,000 VNĐ/ngày</li>
                                        <li>Số sách tối đa có thể mượn: 5 cuốn</li>
                                    </ul>
                                </div>

                                <button type="submit" class="btn btn-primary btn-lg w-100">
                                    <i class="fas fa-check"></i> Xác nhận mượn sách
                                </button>
                            </form>
                        </c:if>

                        <c:if test="${empty book}">
                            <p class="text-muted">Không tìm thấy thông tin sách.</p>
                            <a href="${pageContext.request.contextPath}/book/list"
                               class="btn btn-outline-primary">
                                <i class="fas fa-arrow-left"></i> Quay lại danh sách
                            </a>
                        </c:if>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <%@ include file="../common/footer.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>