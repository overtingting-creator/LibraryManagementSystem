<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>404 - Không tìm thấy trang</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body>
    <div class="container text-center py-5">
        <h1 class="display-1">404</h1>
        <h2>Không tìm thấy trang</h2>
        <p class="text-muted">Trang bạn đang tìm kiếm không tồn tại hoặc đã bị xóa.</p>
        <a href="${pageContext.request.contextPath}/home" class="btn btn-primary">
            <i class="fas fa-home"></i> Về trang chủ
        </a>
    </div>
</body>
</html>