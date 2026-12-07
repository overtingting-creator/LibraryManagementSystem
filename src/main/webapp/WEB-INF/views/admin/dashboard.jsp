<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>
        <c:choose>
            <c:when test="${activePage == 'category'}">Quản lý thể loại - Admin</c:when>
            <c:otherwise>Trung tâm Điều khiển Quản trị (Dashboard) - Thư viện</c:otherwise>
        </c:choose>
    </title>

    <!-- Google Fonts Inter / Plus Jakarta Sans -->
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Plus+Jakarta+Sans:wght@400;500;600;700;800&display=swap" rel="stylesheet">

    <!-- Bootstrap CSS -->
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <!-- Font Awesome -->
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <!-- Custom CSS -->
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">

    <style>
        body {
            font-family: 'Plus Jakarta Sans', sans-serif;
            background-color: #f1f5f9;
        }

        /* Metric KPI Cards */
        .kpi-card {
            border: none;
            border-radius: 18px;
            padding: 24px;
            color: white;
            position: relative;
            overflow: hidden;
            box-shadow: 0 10px 25px rgba(0, 0, 0, 0.06);
            transition: all 0.3s cubic-bezier(0.16, 1, 0.3, 1);
        }

        .kpi-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 16px 32px rgba(0, 0, 0, 0.12);
        }

        .kpi-card-icon-bg {
            position: absolute;
            right: -10px;
            bottom: -15px;
            font-size: 5.5rem;
            opacity: 0.18;
            pointer-events: none;
        }

        .kpi-blue { background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%); }
        .kpi-green { background: linear-gradient(135deg, #059669 0%, #10b981 100%); }
        .kpi-amber { background: linear-gradient(135deg, #d97706 0%, #f59e0b 100%); }
        .kpi-purple { background: linear-gradient(135deg, #7c3aed 0%, #9333ea 100%); }

        /* Dashboard Chart & Table Card */
        .dash-card {
            background: #ffffff;
            border: none;
            border-radius: 18px;
            box-shadow: 0 4px 20px rgba(0, 0, 0, 0.04);
            border: 1px solid #e2e8f0;
            overflow: hidden;
            height: 100%;
        }

        .dash-card-header {
            background: #ffffff;
            border-bottom: 1px solid #f1f5f9;
            padding: 18px 24px;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }

        .dash-card-title {
            font-weight: 700;
            font-size: 1.05rem;
            color: #0f172a;
            margin-bottom: 0;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        /* Avatar icon for User Log */
        .user-log-avatar {
            width: 42px;
            height: 42px;
            border-radius: 50%;
            background: linear-gradient(135deg, #e0f2fe, #bae6fd);
            color: #0284c7;
            display: flex;
            align-items: center;
            justify-content: center;
            font-weight: 700;
            font-size: 0.95rem;
            flex-shrink: 0;
        }

        /* Status badge styles */
        .badge-borrowed {
            background-color: #fef3c7;
            color: #92400e;
            border: 1px solid #fde68a;
        }

        .badge-returned {
            background-color: #d1fae5;
            color: #065f46;
            border: 1px solid #a7f3d0;
        }

        .badge-overdue {
            background-color: #fee2e2;
            color: #991b1b;
            border: 1px solid #fecaca;
        }

        .badge-lost {
            background-color: #f3f4f6;
            color: #374151;
            border: 1px solid #e5e7eb;
        }

        .table > :not(caption) > * > * {
            padding: 14px 18px;
            vertical-align: middle;
        }

        .chart-container {
            position: relative;
            height: 280px;
            width: 100%;
        }
    </style>
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container-fluid px-lg-5 py-4">
        <!-- Notification Alerts -->
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="alert alert-success alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
                <i class="fas fa-check-circle me-2"></i>${sessionScope.successMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="successMessage" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show rounded-3 shadow-sm mb-4" role="alert">
                <i class="fas fa-exclamation-triangle me-2"></i>${sessionScope.errorMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="errorMessage" scope="session"/>
        </c:if>

        <%-- ============================================================== --%>
        <%-- TRƯỜNG HỢP 1: QUẢN LÝ THỂ LOẠI (activePage == 'category') --%>
        <%-- ============================================================== --%>
        <c:if test="${activePage == 'category'}">
            <div class="d-flex justify-content-between align-items-center mb-4">
                <div>
                    <h3 class="fw-bold mb-1"><i class="fas fa-tags text-primary me-2"></i>Quản Lý Thể Loại Sách</h3>
                    <p class="text-muted mb-0">Thêm mới, cập nhật và sắp xếp danh mục phân loại sách trong thư viện</p>
                </div>
                <a href="${pageContext.request.contextPath}/admin/dashboard" class="btn btn-outline-secondary">
                    <i class="fas fa-arrow-left me-1"></i> Quay lại Dashboard
                </a>
            </div>

            <div class="row g-4 mb-4">
                <div class="col-md-4">
                    <div class="card dash-card">
                        <div class="dash-card-header bg-primary text-white">
                            <h5 class="mb-0 text-white fw-bold"><i class="fas fa-plus-circle me-2"></i>Thêm Thể Loại Mới</h5>
                        </div>
                        <div class="card-body p-4">
                            <form action="${pageContext.request.contextPath}/category/add" method="POST">
                                <div class="mb-3">
                                    <label for="name" class="form-label fw-semibold">Tên thể loại *</label>
                                    <input type="text" class="form-control" id="name" name="name" required placeholder="Nhập tên thể loại">
                                </div>
                                <div class="mb-3">
                                    <label for="description" class="form-label fw-semibold">Mô tả</label>
                                    <textarea class="form-control" id="description" name="description" rows="3" placeholder="Nhập mô tả thể loại"></textarea>
                                </div>
                                <button type="submit" class="btn btn-primary w-100 py-2 fw-bold">
                                    <i class="fas fa-save me-1"></i> Thêm Thể Loại
                                </button>
                            </form>
                        </div>
                    </div>
                </div>

                <div class="col-md-8">
                    <div class="card dash-card">
                        <div class="dash-card-header">
                            <h5 class="dash-card-title"><i class="fas fa-list text-primary"></i> Danh Sách Thể Loại Hiện Có</h5>
                            <span class="badge bg-primary-subtle text-primary rounded-pill px-3 py-2 fw-bold">${categories.size()} thể loại</span>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-hover mb-0">
                                    <thead class="table-light">
                                        <tr>
                                            <th>ID</th>
                                            <th>Tên thể loại</th>
                                            <th>Mô tả</th>
                                            <th class="text-end">Thao tác</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:forEach items="${categories}" var="category">
                                            <tr>
                                                <td><span class="badge bg-light text-dark border">#${category.id}</span></td>
                                                <td class="fw-bold text-dark">${category.name}</td>
                                                <td class="text-muted small">${category.description}</td>
                                                <td class="text-end">
                                                    <button type="button" class="btn btn-sm btn-outline-primary me-1"
                                                            data-bs-toggle="modal" data-bs-target="#editModal${category.id}">
                                                        <i class="fas fa-edit"></i>
                                                    </button>
                                                    <form action="${pageContext.request.contextPath}/category/delete" method="POST" class="d-inline"
                                                          onsubmit="return confirm('Bạn có chắc muốn xóa thể loại này?');">
                                                        <input type="hidden" name="id" value="${category.id}">
                                                        <button type="submit" class="btn btn-sm btn-outline-danger">
                                                            <i class="fas fa-trash"></i>
                                                        </button>
                                                    </form>
                                                </td>
                                            </tr>

                                            <!-- Modal sửa thể loại -->
                                            <div class="modal fade" id="editModal${category.id}" tabindex="-1">
                                                <div class="modal-dialog">
                                                    <div class="modal-content">
                                                        <div class="modal-header">
                                                            <h5 class="modal-title fw-bold">Sửa thể loại #${category.id}</h5>
                                                            <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                                                        </div>
                                                        <form action="${pageContext.request.contextPath}/category/update" method="POST">
                                                            <div class="modal-body">
                                                                <input type="hidden" name="id" value="${category.id}">
                                                                <div class="mb-3">
                                                                    <label class="form-label fw-semibold">Tên thể loại *</label>
                                                                    <input type="text" class="form-control" name="name" value="${category.name}" required>
                                                                </div>
                                                                <div class="mb-3">
                                                                    <label class="form-label fw-semibold">Mô tả</label>
                                                                    <textarea class="form-control" name="description" rows="3">${category.description}</textarea>
                                                                </div>
                                                            </div>
                                                            <div class="modal-footer">
                                                                <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                                                                <button type="submit" class="btn btn-primary fw-bold"><i class="fas fa-save me-1"></i> Lưu thay đổi</button>
                                                            </div>
                                                        </form>
                                                    </div>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>


        <%-- ============================================================== --%>
        <%-- TRƯỜNG HỢP 2: DASHBOARD TRUNG TÂM QUẢN TRỊ BÁO CÁO & NHẬT KÝ LOG --%>
        <%-- ============================================================== --%>
        <c:if test="${empty activePage or activePage != 'category'}">
            <!-- Header Dashboard & Shortcut Actions -->
            <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3 mb-4">
                <div>
                    <h2 class="fw-bold text-dark mb-1">
                        <i class="fas fa-chart-line text-primary me-2"></i>Tổng Quan Quản Trị & Báo Cáo
                    </h2>
                    <p class="text-muted mb-0">Hệ thống giám sát thời gian thực số liệu thư viện, đồ thị phân tích và dòng nhật ký hoạt động</p>
                </div>
                <div class="d-flex flex-wrap gap-2">
                    <a href="${pageContext.request.contextPath}/book/add" class="btn btn-primary rounded-pill fw-semibold px-3 shadow-sm">
                        <i class="fas fa-plus-circle me-1"></i> Thêm Sách
                    </a>
                    <a href="${pageContext.request.contextPath}/user/manage" class="btn btn-outline-dark rounded-pill fw-semibold px-3">
                        <i class="fas fa-users-cog me-1"></i> Người Dùng
                    </a>
                    <a href="${pageContext.request.contextPath}/admin/home-settings" class="btn btn-outline-primary rounded-pill fw-semibold px-3">
                        <i class="fas fa-sliders-h me-1"></i> Cài Đặt Trang Chủ
                    </a>
                </div>
            </div>

            <!-- 1. KPI STATS CARDS -->
            <div class="row g-3 mb-4">
                <div class="col-sm-6 col-xl-3">
                    <div class="kpi-card kpi-blue">
                        <span class="text-white-50 text-uppercase fw-bold small">Kho Sách Thư Viện</span>
                        <h3 class="display-6 fw-bold mt-2 mb-1">${stats.totalBooks}</h3>
                        <div class="small text-white-50 d-flex justify-content-between align-items-center">
                            <span>Có sẵn: <strong>${stats.availableBooks}</strong></span>
                            <span>Đang mượn: <strong>${stats.borrowedBooks}</strong></span>
                        </div>
                        <i class="fas fa-book kpi-card-icon-bg"></i>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="kpi-card kpi-green">
                        <span class="text-white-50 text-uppercase fw-bold small">Độc Giả Đăng Ký</span>
                        <h3 class="display-6 fw-bold mt-2 mb-1">${stats.totalUsers}</h3>
                        <div class="small text-white-50">
                            <i class="fas fa-user-check me-1"></i> Thành viên hoạt động
                        </div>
                        <i class="fas fa-users kpi-card-icon-bg"></i>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="kpi-card kpi-amber">
                        <span class="text-white-50 text-uppercase fw-bold small">Lệnh Mượn Sách</span>
                        <h3 class="display-6 fw-bold mt-2 mb-1">${stats.statusBorrowed}</h3>
                        <div class="small text-white-50 d-flex justify-content-between">
                            <span>Đã trả: <strong>${stats.statusReturned}</strong></span>
                            <span class="text-white">Quá hạn: <strong>${stats.statusOverdue}</strong></span>
                        </div>
                        <i class="fas fa-book-reader kpi-card-icon-bg"></i>
                    </div>
                </div>

                <div class="col-sm-6 col-xl-3">
                    <div class="kpi-card kpi-purple">
                        <span class="text-white-50 text-uppercase fw-bold small">Doanh Thu Phí Phạt</span>
                        <h3 class="display-6 fw-bold mt-2 mb-1">
                            <fmt:formatNumber value="${stats.totalFines}" type="number" groupingUsed="true"/> ₫
                        </h3>
                        <div class="small text-white-50">
                            <i class="fas fa-receipt me-1"></i> Tổng tiền phạt thu hồi
                        </div>
                        <i class="fas fa-coins kpi-card-icon-bg"></i>
                    </div>
                </div>
            </div>

            <!-- 2. BIỂU ĐỒ BÁO CÁO THỐNG KÊ (CHARTS) -->
            <div class="row g-4 mb-4">
                <!-- Biểu đồ cột: Tình trạng sách và mượn trả -->
                <div class="col-lg-7">
                    <div class="card dash-card">
                        <div class="dash-card-header">
                            <h5 class="dash-card-title">
                                <i class="fas fa-chart-bar text-primary"></i> Thống Kê Tổng Lượng & Trạng Thái Mượn Trả
                            </h5>
                            <span class="badge bg-light text-secondary border">Real-time</span>
                        </div>
                        <div class="card-body p-4">
                            <div class="chart-container">
                                <canvas id="libraryBarChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Biểu đồ Donut: Cơ cấu phân bổ sách theo thể loại -->
                <div class="col-lg-5">
                    <div class="card dash-card">
                        <div class="dash-card-header">
                            <h5 class="dash-card-title">
                                <i class="fas fa-chart-pie text-success"></i> Tỉ Lệ Sách Theo Thể Loại
                            </h5>
                            <a href="${pageContext.request.contextPath}/category/manage" class="small text-decoration-none fw-semibold">Quản lý</a>
                        </div>
                        <div class="card-body p-4">
                            <div class="chart-container">
                                <canvas id="categoryDonutChart"></canvas>
                            </div>
                        </div>
                    </div>
                </div>
            </div>

            <!-- 3. BẢNG LOG NHẬT KÝ HOẠT ĐỘNG THỜI GIAN THỰC -->
            <div class="row g-4 mb-4">
                <!-- Log 1: Ai vừa gửi lệnh mượn sách & Trạng thái duyệt -->
                <div class="col-xl-8">
                    <div class="card dash-card">
                        <div class="dash-card-header">
                            <div>
                                <h5 class="dash-card-title">
                                    <i class="fas fa-clipboard-list text-warning"></i> Nhật Ký Lệnh Mượn Sách Gần Đây
                                </h5>
                                <small class="text-muted">Theo dõi ai vừa gửi lệnh mượn sách và trạng thái phê duyệt / trả sách</small>
                            </div>
                            <span class="badge bg-warning-subtle text-dark border fw-semibold">10 lệnh mới nhất</span>
                        </div>
                        <div class="card-body p-0">
                            <div class="table-responsive">
                                <table class="table table-hover align-middle mb-0">
                                    <thead class="table-light">
                                        <tr>
                                            <th>Mã</th>
                                            <th>Độc giả (Người mượn)</th>
                                            <th>Tên sách</th>
                                            <th>Ngày mượn</th>
                                            <th>Hạn trả</th>
                                            <th>Trạng thái</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <c:choose>
                                            <c:when test="${not empty recentBorrows}">
                                                <c:forEach items="${recentBorrows}" var="b">
                                                    <tr>
                                                        <td><span class="badge bg-light text-dark border">#${b.id}</span></td>
                                                        <td>
                                                            <div class="fw-bold text-dark">${b.userName}</div>
                                                            <small class="text-muted">Mã bạn đọc: #${b.userId}</small>
                                                        </td>
                                                        <td>
                                                            <div class="fw-semibold text-truncate" style="max-width: 220px;" title="${b.bookTitle}">
                                                                ${b.bookTitle}
                                                            </div>
                                                        </td>
                                                        <td><span class="small text-secondary">${b.borrowDate}</span></td>
                                                        <td><span class="small text-secondary">${b.dueDate}</span></td>
                                                        <td>
                                                            <c:choose>
                                                                <c:when test="${b.status == 'BORROWED'}">
                                                                    <span class="badge badge-borrowed px-3 py-2 rounded-pill fw-bold">
                                                                        <i class="fas fa-clock me-1"></i> Đang mượn (Đã duyệt)
                                                                    </span>
                                                                </c:when>
                                                                <c:when test="${b.status == 'RETURNED'}">
                                                                    <span class="badge badge-returned px-3 py-2 rounded-pill fw-bold">
                                                                        <i class="fas fa-check-circle me-1"></i> Đã trả sách
                                                                    </span>
                                                                </c:when>
                                                                <c:when test="${b.status == 'OVERDUE'}">
                                                                    <span class="badge badge-overdue px-3 py-2 rounded-pill fw-bold">
                                                                        <i class="fas fa-exclamation-circle me-1"></i> Quá hạn
                                                                    </span>
                                                                </c:when>
                                                                <c:otherwise>
                                                                    <span class="badge badge-lost px-3 py-2 rounded-pill fw-bold">
                                                                        ${b.status}
                                                                    </span>
                                                                </c:otherwise>
                                                            </c:choose>
                                                        </td>
                                                    </tr>
                                                </c:forEach>
                                            </c:when>
                                            <c:otherwise>
                                                <tr>
                                                    <td colspan="6" class="text-center py-4 text-muted">
                                                        <i class="fas fa-inbox fa-2x mb-2 opacity-50 d-block"></i>
                                                        Chưa có nhật ký lệnh mượn nào được ghi nhận.
                                                    </td>
                                                </tr>
                                            </c:otherwise>
                                        </c:choose>
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Log 2: Ai vừa đăng ký tài khoản thành viên mới -->
                <div class="col-xl-4">
                    <div class="card dash-card">
                        <div class="dash-card-header">
                            <div>
                                <h5 class="dash-card-title">
                                    <i class="fas fa-user-plus text-info"></i> Thành Viên Vừa Đăng Ký
                                </h5>
                                <small class="text-muted">Nhật ký tài khoản độc giả mới</small>
                            </div>
                            <a href="${pageContext.request.contextPath}/user/manage" class="small text-decoration-none fw-semibold">Xem hết</a>
                        </div>
                        <div class="card-body p-3">
                            <c:choose>
                                <c:when test="${not empty recentUsers}">
                                    <div class="vstack gap-3">
                                        <c:forEach items="${recentUsers}" var="u">
                                            <div class="d-flex align-items-center justify-content-between p-2 rounded-3 border bg-light">
                                                <div class="d-flex align-items-center gap-3">
                                                    <div class="user-log-avatar">
                                                        ${u.fullName.substring(0, 1).toUpperCase()}
                                                    </div>
                                                    <div>
                                                        <h6 class="fw-bold mb-0 text-dark" style="font-size: 0.95rem;">${u.fullName}</h6>
                                                        <small class="text-muted">@${u.username} &bull; ${u.email}</small>
                                                    </div>
                                                </div>
                                                <div class="text-end">
                                                    <span class="badge ${u.role == 'ADMIN' ? 'bg-danger' : (u.role == 'LIBRARIAN' ? 'bg-warning text-dark' : 'bg-primary')} rounded-pill">
                                                        ${u.role}
                                                    </span>
                                                    <small class="d-block text-muted mt-1" style="font-size: 0.75rem;">
                                                        <fmt:formatDate value="${u.createdAt}" pattern="dd/MM/yyyy HH:mm"/>
                                                    </small>
                                                </div>
                                            </div>
                                        </c:forEach>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="text-center py-4 text-muted">
                                        <i class="fas fa-users-slash fa-2x mb-2 opacity-50 d-block"></i>
                                        Chưa có thành viên mới đăng ký.
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
            </div>
        </c:if>
    </div>

    <%@ include file="../common/footer.jsp" %>

    <!-- Bootstrap & Chart.js -->
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>

    <c:if test="${empty activePage or activePage != 'category'}">
        <script>
            // 1. Biểu đồ cột: Thống kê tổng quan sách & Trạng thái mượn
            const barCtx = document.getElementById('libraryBarChart');
            if (barCtx) {
                new Chart(barCtx.getContext('2d'), {
                    type: 'bar',
                    data: {
                        labels: ['Tổng số sách', 'Sách sẵn có', 'Đang mượn', 'Đã trả hoàn tất', 'Quá hạn', 'Tổng độc giả'],
                        datasets: [{
                            label: 'Số lượng thực tế',
                            data: [
                                ${stats.totalBooks},
                                ${stats.availableBooks},
                                ${stats.borrowedBooks},
                                ${stats.statusReturned},
                                ${stats.statusOverdue},
                                ${stats.totalUsers}
                            ],
                            backgroundColor: [
                                'rgba(30, 60, 114, 0.85)',
                                'rgba(16, 185, 129, 0.85)',
                                'rgba(245, 158, 11, 0.85)',
                                'rgba(59, 130, 246, 0.85)',
                                'rgba(239, 68, 68, 0.85)',
                                'rgba(147, 51, 234, 0.85)'
                            ],
                            borderRadius: 8,
                            borderWidth: 0
                        }]
                    },
                    options: {
                        responsive: true,
                        maintainAspectRatio: false,
                        plugins: {
                            legend: { display: false }
                        },
                        scales: {
                            y: {
                                beginAtZero: true,
                                grid: { color: '#f1f5f9' },
                                ticks: { precision: 0 }
                            },
                            x: {
                                grid: { display: false }
                            }
                        }
                    }
                });
            }

            // 2. Biểu đồ Donut: Phân bổ đầu sách theo thể loại
            const donutCtx = document.getElementById('categoryDonutChart');
            if (donutCtx) {
                const catLabels = [];
                const catData = [];
                <c:forEach items="${categoryStats}" var="entry">
                    catLabels.push("${entry.key}");
                    catData.push(${entry.value});
                </c:forEach>

                // Fallback nếu chưa có thể loại
                if (catLabels.length === 0) {
                    catLabels.push("Sách chung", "Công nghệ", "Kinh tế", "Văn học");
                    catData.push(10, 5, 8, 12);
                }

                new Chart(donutCtx.getContext('2d'), {
                    type: 'doughnut',
                    data: {
                        labels: catLabels,
                        datasets: [{
                            data: catData,
                            backgroundColor: [
                                '#3b82f6', '#10b981', '#f59e0b', '#8b5cf6',
                                '#ec4899', '#06b6d4', '#f97316', '#64748b'
                            ],
                            borderWidth: 3,
                            borderColor: '#ffffff'
                        }]
                    },
                    options: {
                        responsive: true,
                        maintainAspectRatio: false,
                        plugins: {
                            legend: {
                                position: 'bottom',
                                labels: { boxWidth: 14, padding: 12 }
                            }
                        },
                        cutout: '65%'
                    }
                });
            }
        </script>
    </c:if>
</body>
</html>