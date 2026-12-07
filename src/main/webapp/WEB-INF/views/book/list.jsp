<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Danh sách sách - Thư viện</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <h2 class="mb-4">Danh sách sách</h2>

        <!-- Search and Filter -->
        <div class="row mb-4">
            <div class="col-md-8">
                <form action="${pageContext.request.contextPath}/book/list" method="GET" class="d-flex">
                    <input type="text" name="keyword" class="form-control me-2"
                           placeholder="Tìm kiếm sách..." value="${keyword}">
                    <button type="submit" class="btn btn-primary">
                        <i class="fas fa-search"></i>
                    </button>
                </form>
            </div>
            <div class="col-md-4">
                <select class="form-select" onchange="window.location.href='${pageContext.request.contextPath}/book/list?categoryId=' + this.value">
                    <option value="">Tất cả thể loại</option>
                    <c:forEach items="${categories}" var="category">
                        <option value="${category.id}" ${category.id == categoryId ? 'selected' : ''}>
                            ${category.name}
                        </option>
                    </c:forEach>
                </select>
            </div>
        </div>

        <!-- AI Search -->
        <div class="card mb-4">
            <div class="card-body">
                <h5 class="card-title">
                    <i class="fas fa-robot text-primary"></i> Tìm kiếm thông minh bằng AI
                </h5>
                <div class="input-group">
                    <input type="text" id="aiSearchInput" class="form-control"
                           placeholder="Ví dụ: Tìm sách về phát triển bản thân cho người mới bắt đầu">
                    <button class="btn btn-success" onclick="performAISearch()">
                        <i class="fas fa-magic"></i> Tìm kiếm AI
                    </button>
                </div>
                <div id="aiSearchResults" class="mt-3"></div>
            </div>
        </div>

        <!-- Books Grid -->
        <div class="row">
            <c:forEach items="${books}" var="book">
                <div class="col-md-3 mb-4">
                    <div class="card h-100 shadow-sm">
                        <div class="card-img-top bg-light text-center py-4">
                            <c:choose>
                                <c:when test="${not empty book.coverImage}">
                                    <img src="${pageContext.request.contextPath}/uploads/books/${book.coverImage}"
                                         alt="${book.title}" class="img-fluid" style="max-height: 150px;">
                                </c:when>
                                <c:otherwise>
                                    <i class="fas fa-book fa-3x text-secondary"></i>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="card-body">
                            <h5 class="card-title text-truncate" title="${book.title}">${book.title}</h5>
                            <p class="card-text text-muted mb-1">${book.author}</p>
                            <p class="card-text">
                                <span class="badge bg-secondary">${book.categoryName}</span>
                                <c:if test="${book.availableQuantity > 0}">
                                    <span class="badge bg-success">Còn ${book.availableQuantity}</span>
                                </c:if>
                                <c:if test="${book.availableQuantity == 0}">
                                    <span class="badge bg-danger">Hết sách</span>
                                </c:if>
                            </p>
                            <c:if test="${book.averageRating > 0}">
                                <div class="mb-2">
                                    <c:forEach begin="1" end="5" var="i">
                                        <i class="fas fa-star ${i <= book.averageRating ? 'text-warning' : 'text-muted'}"></i>
                                    </c:forEach>
                                    <small class="text-muted">(${book.reviewCount} đánh giá)</small>
                                </div>
                            </c:if>
                        </div>
                        <div class="card-footer bg-white">
                            <a href="${pageContext.request.contextPath}/book/detail?id=${book.id}"
                               class="btn btn-primary btn-sm w-100">
                                <i class="fas fa-info-circle"></i> Chi tiết
                            </a>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>

        <!-- Pagination -->
        <c:if test="${totalPages > 1}">
            <nav aria-label="Page navigation" class="mt-4">
                <ul class="pagination justify-content-center">
                    <li class="page-item ${currentPage == 1 ? 'disabled' : ''}">
                        <a class="page-link" href="${pageContext.request.contextPath}/book/list?page=${currentPage - 1}&keyword=${keyword}&categoryId=${categoryId}">
                            Trước
                        </a>
                    </li>

                    <c:forEach begin="1" end="${totalPages}" var="i">
                        <li class="page-item ${currentPage == i ? 'active' : ''}">
                            <a class="page-link" href="${pageContext.request.contextPath}/book/list?page=${i}&keyword=${keyword}&categoryId=${categoryId}">
                                ${i}
                            </a>
                        </li>
                    </c:forEach>

                    <li class="page-item ${currentPage == totalPages ? 'disabled' : ''}">
                        <a class="page-link" href="${pageContext.request.contextPath}/book/list?page=${currentPage + 1}&keyword=${keyword}&categoryId=${categoryId}">
                            Sau
                        </a>
                    </li>
                </ul>
            </nav>
        </c:if>
    </div>

    <%@ include file="../common/footer.jsp" %>
    <%@ include file="../ai/chatbot-widget.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/ai-search.js"></script>
</body>
</html>