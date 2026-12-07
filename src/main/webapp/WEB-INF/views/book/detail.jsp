<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${book.title} - Chi tiết sách</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <div class="row">
            <!-- Book Image -->
            <div class="col-md-4">
                <div class="card">
                    <div class="card-body text-center">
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
                </div>
            </div>

            <!-- Book Details -->
            <div class="col-md-8">
                <h2 class="mb-3">${book.title}</h2>
                <p class="text-muted">Tác giả: <strong>${book.author}</strong></p>
                <p class="text-muted">Nhà xuất bản: ${book.publisher}</p>
                <p class="text-muted">ISBN: ${book.isbn}</p>
                <p class="text-muted">Năm xuất bản: ${book.publishedYear}</p>
                <p class="text-muted">Thể loại: <span class="badge bg-secondary">${book.categoryName}</span></p>

                <div class="mb-3">
                    <c:choose>
                        <c:when test="${book.availableQuantity > 0}">
                            <span class="badge bg-success">Còn ${book.availableQuantity}/${book.quantity} cuốn</span>
                        </c:when>
                        <c:otherwise>
                            <span class="badge bg-danger">Hết sách</span>
                        </c:otherwise>
                    </c:choose>
                </div>

                <c:if test="${book.averageRating > 0}">
                    <div class="mb-3">
                        <c:forEach begin="1" end="5" var="i">
                            <i class="fas fa-star ${i <= book.averageRating ? 'text-warning' : 'text-muted'}"></i>
                        </c:forEach>
                        <span class="ms-2">${book.averageRating}/5 (${book.reviewCount} đánh giá)</span>
                    </div>
                </c:if>

                <div class="mb-4">
                    <h5>Mô tả</h5>
                    <p>${book.description}</p>
                </div>

                <c:if test="${not empty sessionScope.user}">
                    <c:choose>
                        <c:when test="${book.availableQuantity > 0}">
                            <a href="${pageContext.request.contextPath}/borrow/request?bookId=${book.id}"
                               class="btn btn-primary btn-lg">
                                <i class="fas fa-book-reader"></i> Mượn sách
                            </a>
                        </c:when>
                        <c:otherwise>
                            <button class="btn btn-secondary btn-lg" disabled>
                                <i class="fas fa-ban"></i> Hết sách
                            </button>
                        </c:otherwise>
                    </c:choose>
                </c:if>
                <c:if test="${empty sessionScope.user}">
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-primary btn-lg">
                        <i class="fas fa-sign-in-alt"></i> Đăng nhập để mượn sách
                    </a>
                </c:if>
            </div>
        </div>

        <!-- Reviews Section -->
        <div class="row mt-5">
            <div class="col-12">
                <h3>Đánh giá từ độc giả</h3>

                <!-- Review Form -->
                <c:if test="${not empty sessionScope.user && !hasReviewed}">
                    <div class="card mb-4">
                        <div class="card-body">
                            <h5>Viết đánh giá của bạn</h5>
                            <form action="${pageContext.request.contextPath}/review/add" method="POST">
                                <input type="hidden" name="bookId" value="${book.id}">
                                <div class="mb-3">
                                    <label class="form-label">Đánh giá</label>
                                    <select name="rating" class="form-select" required>
                                        <option value="5">5 sao - Xuất sắc</option>
                                        <option value="4">4 sao - Tốt</option>
                                        <option value="3">3 sao - Bình thường</option>
                                        <option value="2">2 sao - Tạm được</option>
                                        <option value="1">1 sao - Không hay</option>
                                    </select>
                                </div>
                                <div class="mb-3">
                                    <label class="form-label">Bình luận</label>
                                    <textarea name="comment" class="form-control" rows="3" required></textarea>
                                </div>
                                <button type="submit" class="btn btn-primary">Gửi đánh giá</button>
                            </form>
                        </div>
                    </div>
                </c:if>

                <!-- Reviews List -->
                <c:forEach items="${reviews}" var="review">
                    <div class="card mb-3">
                        <div class="card-body">
                            <div class="d-flex justify-content-between">
                                <h6 class="card-subtitle mb-2 text-muted">${review.userName}</h6>
                                <small class="text-muted">
                                    <fmt:formatDate value="${review.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                </small>
                            </div>
                            <div class="mb-2">
                                <c:forEach begin="1" end="5" var="i">
                                    <i class="fas fa-star ${i <= review.rating ? 'text-warning' : 'text-muted'}"></i>
                                </c:forEach>
                            </div>
                            <p class="card-text">${review.comment}</p>
                        </div>
                    </div>
                </c:forEach>

                <c:if test="${empty reviews}">
                    <p class="text-muted">Chưa có đánh giá nào cho cuốn sách này.</p>
                </c:if>
            </div>
        </div>

        <!-- Related Books -->
        <c:if test="${not empty relatedBooks}">
            <div class="row mt-5">
                <div class="col-12">
                    <h3>Sách cùng thể loại</h3>
                    <div class="row">
                        <c:forEach items="${relatedBooks}" var="relatedBook">
                            <div class="col-md-3 mb-3">
                                <div class="card h-100">
                                    <div class="card-body">
                                        <h6 class="card-title text-truncate">${relatedBook.title}</h6>
                                        <p class="card-text text-muted">${relatedBook.author}</p>
                                        <a href="${pageContext.request.contextPath}/book/detail?id=${relatedBook.id}"
                                           class="btn btn-sm btn-outline-primary">Chi tiết</a>
                                    </div>
                                </div>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </div>
        </c:if>
    </div>

    <%@ include file="../common/footer.jsp" %>
    <%@ include file="../ai/chatbot-widget.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>