<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${isEdit ? 'Sửa sách' : 'Thêm sách'} - Thư viện</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <h2 class="mb-4">${isEdit ? 'Sửa thông tin sách' : 'Thêm sách mới'}</h2>

        <c:if test="${not empty error}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                ${error}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
        </c:if>

        <form action="${pageContext.request.contextPath}/book/${isEdit ? 'edit' : 'add'}"
              method="POST" enctype="multipart/form-data">

            <c:if test="${isEdit}">
                <input type="hidden" name="id" value="${book.id}">
            </c:if>

            <div class="row">
                <div class="col-md-8">
                    <div class="card mb-4">
                        <div class="card-header">
                            <h5 class="mb-0">Thông tin cơ bản</h5>
                        </div>
                        <div class="card-body">
                            <div class="mb-3">
                                <label for="title" class="form-label">Tên sách *</label>
                                <input type="text" class="form-control" id="title" name="title"
                                       value="${book.title}" required>
                            </div>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="author" class="form-label">Tác giả *</label>
                                    <input type="text" class="form-control" id="author" name="author"
                                           value="${book.author}" required>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="publisher" class="form-label">Nhà xuất bản</label>
                                    <input type="text" class="form-control" id="publisher" name="publisher"
                                           value="${book.publisher}">
                                </div>
                            </div>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="isbn" class="form-label">ISBN</label>
                                    <input type="text" class="form-control" id="isbn" name="isbn"
                                           value="${book.isbn}">
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="publishedYear" class="form-label">Năm xuất bản</label>
                                    <input type="number" class="form-control" id="publishedYear"
                                           name="publishedYear" value="${book.publishedYear}"
                                           min="1000" max="2030">
                                </div>
                            </div>

                            <div class="row">
                                <div class="col-md-6 mb-3">
                                    <label for="categoryId" class="form-label">Thể loại *</label>
                                    <select class="form-select" id="categoryId" name="categoryId" required>
                                        <option value="">Chọn thể loại</option>
                                        <c:forEach items="${categories}" var="category">
                                            <option value="${category.id}"
                                                ${book.categoryId == category.id ? 'selected' : ''}>
                                                ${category.name}
                                            </option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-md-6 mb-3">
                                    <label for="quantity" class="form-label">Số lượng *</label>
                                    <input type="number" class="form-control" id="quantity"
                                           name="quantity" value="${book.quantity}"
                                           min="0" required>
                                </div>
                            </div>

                            <div class="mb-3">
                                <label for="description" class="form-label">Mô tả</label>
                                <textarea class="form-control" id="description" name="description"
                                          rows="5">${book.description}</textarea>
                            </div>
                        </div>
                    </div>
                </div>

                <div class="col-md-4">
                    <div class="card mb-4">
                        <div class="card-header">
                            <h5 class="mb-0">Ảnh bìa</h5>
                        </div>
                        <div class="card-body">
                            <c:if test="${not empty book.coverImage}">
                                <div class="mb-3">
                                    <img src="${pageContext.request.contextPath}/uploads/books/${book.coverImage}"
                                         alt="Book cover" class="img-fluid">
                                </div>
                            </c:if>
                            <input type="file" class="form-control" name="coverImage"
                                   accept="image/*">
                            <small class="text-muted">Chọn ảnh bìa sách (tối đa 10MB)</small>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-body">
                            <button type="submit" class="btn btn-primary w-100 mb-2">
                                <i class="fas fa-save"></i> ${isEdit ? 'Cập nhật' : 'Thêm sách'}
                            </button>
                            <a href="${pageContext.request.contextPath}/book/list"
                               class="btn btn-outline-secondary w-100">
                                <i class="fas fa-arrow-left"></i> Quay lại
                            </a>
                        </div>
                    </div>
                </div>
            </div>
        </form>
    </div>

    <%@ include file="../common/footer.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>