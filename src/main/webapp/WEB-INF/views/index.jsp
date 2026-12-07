<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Trang chủ - Hệ thống Thư Viện Số Thông Minh & Trợ Lý AI</title>

    <!-- Google Fonts -->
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
            background-color: #f8fafc;
        }

        .sticky-sidebar {
            position: sticky;
            top: 80px;
            max-height: calc(100vh - 90px);
            overflow-y: auto;
            scrollbar-width: none;
        }
        .sticky-sidebar::-webkit-scrollbar {
            display: none;
        }

        .hero-carousel-item {
            min-height: 300px;
            max-height: 320px;
            display: flex;
            align-items: center;
        }

        .section-title {
            font-size: 1.5rem !important;
        }

        .section-tag {
            font-size: 0.75rem !important;
        }

        .book-cover-wrap {
            height: 120px !important;
        }
    </style>
</head>
<body>
    <%@ include file="common/header.jsp" %>

    <%-- ================= 1. HERO SLIDER ================= --%>
    <section class="hero-slider-section">
        <div id="homeHeroCarousel" class="carousel slide carousel-fade" data-bs-ride="carousel" data-bs-interval="5000">
            <div class="carousel-inner">
                <c:choose>
                    <c:when test="${not empty homeConfig.slides}">
                        <c:set var="activeSlideRendered" value="false" />
                        <c:forEach items="${homeConfig.slides}" var="slide" varStatus="loop">
                            <c:if test="${slide.active}">
                                <div class="carousel-item hero-carousel-item ${!activeSlideRendered ? 'active' : ''}"
                                     style="background: ${slide.gradient};">
                                    <div class="container py-4">
                                        <div class="row align-items-center">
                                            <div class="col-lg-8 text-white">
                                                <span class="hero-badge">
                                                    <i class="fas fa-sparkles text-warning me-1"></i> ${slide.badge}
                                                </span>
                                                <h1 class="fw-bold mb-2" style="font-size: 1.8rem;">${slide.title}</h1>
                                                <p class="text-white-50 mb-3" style="font-size: 0.9rem;">${slide.description}</p>
                                                <a href="${pageContext.request.contextPath}${slide.buttonUrl}"
                                                   class="btn btn-light fw-bold rounded-pill px-4">
                                                    <i class="fas fa-book-open me-2 text-primary"></i>${slide.buttonText}
                                                </a>
                                            </div>
                                            <div class="col-lg-4 d-none d-lg-block text-center">
                                                <i class="${slide.icon} fa-4x text-white opacity-75"></i>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                                <c:set var="activeSlideRendered" value="true" />
                            </c:if>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <div class="carousel-item hero-carousel-item active" style="background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);">
                            <div class="container py-4">
                                <div class="row align-items-center">
                                    <div class="col-lg-8 text-white">
                                        <span class="hero-badge"><i class="fas fa-robot text-warning me-1"></i> Thư viện 4.0</span>
                                        <h1 class="fw-bold mb-2" style="font-size: 1.8rem;">Thư Viện Số Kỷ Nguyên AI</h1>
                                        <p class="text-white-50 mb-3" style="font-size: 0.9rem;">Khám phá hàng ngàn đầu sách với trợ lý AI.</p>
                                        <a href="${pageContext.request.contextPath}/book/list" class="btn btn-light fw-bold rounded-pill px-4">
                                            <i class="fas fa-book-reader me-2 text-primary"></i>Khám phá sách
                                        </a>
                                    </div>
                                    <div class="col-lg-4 d-none d-lg-block text-center">
                                        <i class="fas fa-robot fa-4x text-white opacity-75"></i>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </c:otherwise>
                </c:choose>
            </div>
        </div>
    </section>

    <%-- ================= 2. QUICK SEARCH (Đặt riêng, không chèn banner) ================= --%>
    <section class="py-3 bg-white border-bottom">
        <div class="container">
            <div class="row justify-content-center">
                <div class="col-lg-10">
                    <div class="card shadow-sm border-0 rounded-3">
                        <div class="card-body p-2">
                            <form action="${pageContext.request.contextPath}/book/list" method="GET" class="row g-2 align-items-center">
                                <div class="col-md-7">
                                    <div class="input-group">
                                        <span class="input-group-text bg-transparent border-0 text-muted ps-3">
                                            <i class="fas fa-search"></i>
                                        </span>
                                        <input type="text" name="keyword" class="form-control border-0"
                                               placeholder="Tìm theo tên sách hoặc tác giả..."
                                               id="searchInput"
                                               style="padding: 10px 15px;">
                                    </div>
                                </div>
                                <div class="col-md-3">
                                    <select name="categoryId" class="form-select border-0">
                                        <option value="">Tất cả thể loại</option>
                                        <c:forEach items="${categories}" var="cat">
                                            <option value="${cat.id}">${cat.name}</option>
                                        </c:forEach>
                                    </select>
                                </div>
                                <div class="col-md-2 d-flex gap-1">
                                    <button type="submit" class="btn btn-primary flex-grow-1 rounded-3 py-2">
                                        <i class="fas fa-search"></i> Tìm
                                    </button>
                                    <button type="button" class="btn btn-outline-success rounded-3 py-2"
                                            data-bs-toggle="modal" data-bs-target="#aiSearchModal"
                                            title="Tìm kiếm AI">
                                        <i class="fas fa-robot"></i>
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <%-- ================= 3. MAIN CONTENT: 2 CỘT ================= --%>
    <section class="py-4">
        <div class="container">
            <div class="row g-4">

                <%-- ===== CỘT TRÁI ===== --%>
                <div class="col-lg-8">

                    <%-- Featured Books --%>
                    <div class="mb-4">
                        <div class="d-flex justify-content-between align-items-end mb-3">
                            <div>
                                <span class="section-tag text-primary"><i class="fas fa-star me-1"></i> Nổi Bật</span>
                                <h2 class="section-title mb-0 fw-bold">Sách Nổi Bật</h2>
                            </div>
                            <a href="${pageContext.request.contextPath}/book/list" class="btn btn-outline-primary btn-sm rounded-pill px-3">Xem tất cả</a>
                        </div>
                        <div class="row g-3">
                            <c:choose>
                                <c:when test="${not empty featuredBooks}">
                                    <c:forEach items="${featuredBooks}" var="book" varStatus="loop">
                                        <c:if test="${loop.index < 8}">
                                            <div class="col-6 col-md-4 col-lg-3">
                                                <div class="card h-100 shadow-sm border-0">
                                                    <div class="text-center py-3" style="background: linear-gradient(135deg, #1e293b, #334155);">
                                                        <i class="fas fa-book-open fa-2x text-white"></i>
                                                    </div>
                                                    <div class="card-body p-2">
                                                        <h6 class="fw-bold text-dark mb-1 text-truncate" style="font-size: 0.8rem;">${book.title}</h6>
                                                        <p class="text-muted mb-1" style="font-size: 0.7rem;">${book.author}</p>
                                                        <c:if test="${book.averageRating > 0}">
                                                            <div class="d-flex align-items-center gap-1 mb-1">
                                                                <span class="text-warning" style="font-size: 0.7rem;">
                                                                    <i class="fas fa-star"></i>
                                                                    <fmt:formatNumber value="${book.averageRating}" pattern="#.#"/>
                                                                </span>
                                                                <span class="text-muted" style="font-size: 0.7rem;">(${book.reviewCount})</span>
                                                            </div>
                                                        </c:if>
                                                        <div class="d-flex justify-content-between align-items-center">
                                                            <span class="badge ${book.availableQuantity > 0 ? 'bg-success' : 'bg-danger'}" style="font-size: 0.65rem;">
                                                                ${book.availableQuantity > 0 ? 'Còn '.concat(book.availableQuantity) : 'Hết'}
                                                            </span>
                                                            <a href="${pageContext.request.contextPath}/book/detail?id=${book.id}"
                                                               class="btn btn-primary btn-sm rounded-pill px-2 py-0" style="font-size: 0.7rem;">Chi tiết</a>
                                                        </div>
                                                    </div>
                                                </div>
                                            </div>
                                        </c:if>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <div class="col-12 text-center py-4 text-muted">Đang cập nhật...</div>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <%-- Latest Books --%>
                    <div>
                        <div class="d-flex justify-content-between align-items-end mb-3">
                            <div>
                                <span class="section-tag text-primary"><i class="fas fa-clock me-1"></i> Mới Cập Nhật</span>
                                <h2 class="section-title mb-0 fw-bold">Sách Mới Lên Kệ</h2>
                            </div>
                            <a href="${pageContext.request.contextPath}/book/list" class="btn btn-outline-secondary btn-sm rounded-pill px-3">Xem tất cả</a>
                        </div>
                        <div class="row g-3">
                            <c:forEach items="${latestBooks}" var="book" varStatus="loop">
                                <c:if test="${loop.index < 8}">
                                    <div class="col-6 col-md-4 col-lg-3">
                                        <div class="card h-100 shadow-sm border-0">
                                            <div class="text-center py-3" style="background: linear-gradient(135deg, #334155, #475569);">
                                                <i class="fas fa-book fa-2x text-white"></i>
                                            </div>
                                            <div class="card-body p-2">
                                                <h6 class="fw-bold text-dark mb-1 text-truncate" style="font-size: 0.8rem;">${book.title}</h6>
                                                <p class="text-muted mb-1" style="font-size: 0.7rem;">${book.author}</p>
                                                <div class="d-flex justify-content-between align-items-center">
                                                    <span class="badge ${book.availableQuantity > 0 ? 'bg-success' : 'bg-secondary'}" style="font-size: 0.65rem;">
                                                        ${book.availableQuantity > 0 ? 'Sẵn sàng' : 'Hết'}
                                                    </span>
                                                    <a href="${pageContext.request.contextPath}/book/detail?id=${book.id}"
                                                       class="btn btn-outline-primary btn-sm rounded-pill px-2 py-0" style="font-size: 0.7rem;">Xem</a>
                                                </div>
                                            </div>
                                        </div>
                                    </div>
                                </c:if>
                            </c:forEach>
                        </div>
                    </div>
                </div>

                <%-- ===== CỘT PHẢI: Sticky ===== --%>
                <div class="col-lg-4">
                    <div class="sticky-sidebar">
                        <%-- Top Borrowed --%>
                        <div class="card border-0 shadow-sm mb-3">
                            <div class="card-header bg-white border-0 pb-0 pt-2">
                                <span class="section-tag text-primary"><i class="fas fa-hand-holding-heart me-1"></i> Thuê Nhiều</span>
                                <h6 class="fw-bold mb-2">Top Sách Được Thuê</h6>
                                <div class="d-flex gap-1 mb-2">
                                    <a href="?borrowPeriod=week&salesPeriod=${salesPeriod}" class="btn btn-sm ${borrowPeriod == 'week' ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-2 py-0" style="font-size: 0.7rem;">Tuần</a>
                                    <a href="?borrowPeriod=month&salesPeriod=${salesPeriod}" class="btn btn-sm ${borrowPeriod == 'month' ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-2 py-0" style="font-size: 0.7rem;">Tháng</a>
                                    <a href="?borrowPeriod=year&salesPeriod=${salesPeriod}" class="btn btn-sm ${borrowPeriod == 'year' ? 'btn-primary' : 'btn-outline-primary'} rounded-pill px-2 py-0" style="font-size: 0.7rem;">Năm</a>
                                </div>
                            </div>
                            <div class="card-body pt-0">
                                <c:choose>
                                    <c:when test="${not empty topBorrowedBooks}">
                                        <c:forEach items="${topBorrowedBooks}" var="book" varStatus="loop">
                                            <c:if test="${loop.index < 5}">
                                                <a href="${pageContext.request.contextPath}/book/detail?id=${book.id}" class="text-decoration-none">
                                                    <div class="d-flex align-items-center gap-2 p-1 border-bottom">
                                                        <span class="rank-badge ${loop.index == 0 ? 'rank-1' : (loop.index == 1 ? 'rank-2' : (loop.index == 2 ? 'rank-3' : 'rank-other'))}" style="width:22px;height:22px;font-size:0.65rem;border-radius:50%;display:flex;align-items:center;justify-content:center;font-weight:bold;flex-shrink:0;">
                                                            ${loop.index + 1}
                                                        </span>
                                                        <div class="flex-grow-1 min-width-0">
                                                            <div class="fw-bold text-dark text-truncate" style="font-size: 0.75rem;">${book.title}</div>
                                                            <small class="text-muted" style="font-size: 0.7rem;">${book.author}</small>
                                                        </div>
                                                    </div>
                                                </a>
                                            </c:if>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="text-center py-2 text-muted small">Chưa có dữ liệu</div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>

                        <%-- Top Selling --%>
                        <div class="card border-0 shadow-sm">
                            <div class="card-header bg-white border-0 pb-0 pt-2">
                                <span class="section-tag text-danger"><i class="fas fa-fire me-1"></i> Bán Chạy</span>
                                <h6 class="fw-bold mb-2">Top Sách Bán Chạy</h6>
                                <div class="d-flex gap-1 mb-2">
                                    <a href="?borrowPeriod=${borrowPeriod}&salesPeriod=week" class="btn btn-sm ${salesPeriod == 'week' ? 'btn-danger' : 'btn-outline-danger'} rounded-pill px-2 py-0" style="font-size: 0.7rem;">Tuần</a>
                                    <a href="?borrowPeriod=${borrowPeriod}&salesPeriod=month" class="btn btn-sm ${salesPeriod == 'month' ? 'btn-danger' : 'btn-outline-danger'} rounded-pill px-2 py-0" style="font-size: 0.7rem;">Tháng</a>
                                    <a href="?borrowPeriod=${borrowPeriod}&salesPeriod=year" class="btn btn-sm ${salesPeriod == 'year' ? 'btn-danger' : 'btn-outline-danger'} rounded-pill px-2 py-0" style="font-size: 0.7rem;">Năm</a>
                                </div>
                            </div>
                            <div class="card-body pt-0">
                                <c:choose>
                                    <c:when test="${not empty topSellingBooks}">
                                        <c:forEach items="${topSellingBooks}" var="book" varStatus="loop">
                                            <c:if test="${loop.index < 5}">
                                                <a href="${pageContext.request.contextPath}/book/detail?id=${book.id}" class="text-decoration-none">
                                                    <div class="d-flex align-items-center gap-2 p-1 border-bottom">
                                                        <span class="rank-badge ${loop.index == 0 ? 'rank-1' : (loop.index == 1 ? 'rank-2' : (loop.index == 2 ? 'rank-3' : 'rank-other'))}" style="width:22px;height:22px;font-size:0.65rem;border-radius:50%;display:flex;align-items:center;justify-content:center;font-weight:bold;flex-shrink:0;">
                                                            ${loop.index + 1}
                                                        </span>
                                                        <div class="flex-grow-1 min-width-0">
                                                            <div class="fw-bold text-dark text-truncate" style="font-size: 0.75rem;">${book.title}</div>
                                                            <small class="text-muted" style="font-size: 0.7rem;">${book.author}</small>
                                                        </div>
                                                    </div>
                                                </a>
                                            </c:if>
                                        </c:forEach>
                                    </c:when>
                                    <c:otherwise>
                                        <div class="text-center py-2 text-muted small">Chưa có dữ liệu</div>
                                    </c:otherwise>
                                </c:choose>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <%-- ================= 4. CATEGORIES ================= --%>
    <c:if test="${not empty categories}">
        <section class="py-4 bg-white border-top">
            <div class="container">
                <div class="text-center mb-3">
                    <span class="section-tag text-primary"><i class="fas fa-th-large me-1"></i> Danh Mục</span>
                    <h2 class="section-title mb-0 fw-bold">Khám Phá Theo Thể Loại</h2>
                </div>
                <div class="row g-2 justify-content-center">
                    <c:forEach items="${categories}" var="cat" varStatus="loop">
                        <c:if test="${loop.index < 8}">
                            <div class="col-6 col-md-4 col-lg-3">
                                <a href="${pageContext.request.contextPath}/book/list?categoryId=${cat.id}"
                                   class="d-flex align-items-center gap-2 p-2 border rounded-3 text-decoration-none bg-light">
                                    <div class="d-flex align-items-center justify-content-center"
                                         style="width:35px;height:35px;border-radius:8px;background:#e0e7ff;color:#4f46e5;font-size:1rem;flex-shrink:0;">
                                        <i class="fas ${loop.index % 4 == 0 ? 'fa-book' : (loop.index % 4 == 1 ? 'fa-flask' : (loop.index % 4 == 2 ? 'fa-landmark' : 'fa-graduation-cap'))}"></i>
                                    </div>
                                    <div class="min-width-0">
                                        <div class="fw-bold text-dark text-truncate" style="font-size: 0.8rem;">${cat.name}</div>
                                        <small class="text-muted" style="font-size: 0.7rem;">Xem sách</small>
                                    </div>
                                </a>
                            </div>
                        </c:if>
                    </c:forEach>
                </div>
            </div>
        </section>
    </c:if>

    <%-- ================= 5. HOW IT WORKS ================= --%>
    <section class="py-4 bg-light border-top">
        <div class="container">
            <div class="text-center mb-3">
                <span class="section-tag text-primary"><i class="fas fa-check-circle me-1"></i> Quy Trình</span>
                <h2 class="section-title mb-0 fw-bold">Quy Trình Mượn Sách 4 Bước</h2>
            </div>
            <div class="row g-3">
                <div class="col-6 col-md-3">
                    <div class="text-center p-2 bg-white border rounded-3 h-100">
                        <div class="mx-auto mb-2 d-flex align-items-center justify-content-center"
                             style="width:30px;height:30px;border-radius:50%;background:#007bff;color:white;font-weight:bold;font-size:0.85rem;">1</div>
                        <h6 class="fw-bold mb-1" style="font-size: 0.8rem;">Tìm kiếm & AI</h6>
                        <p class="text-muted mb-0" style="font-size: 0.7rem;">Tra cứu nhanh hoặc hỏi AI.</p>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="text-center p-2 bg-white border rounded-3 h-100">
                        <div class="mx-auto mb-2 d-flex align-items-center justify-content-center"
                             style="width:30px;height:30px;border-radius:50%;background:#007bff;color:white;font-weight:bold;font-size:0.85rem;">2</div>
                        <h6 class="fw-bold mb-1" style="font-size: 0.8rem;">Đặt Mượn Online</h6>
                        <p class="text-muted mb-0" style="font-size: 0.7rem;">Nhấn mượn trực tiếp.</p>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="text-center p-2 bg-white border rounded-3 h-100">
                        <div class="mx-auto mb-2 d-flex align-items-center justify-content-center"
                             style="width:30px;height:30px;border-radius:50%;background:#007bff;color:white;font-weight:bold;font-size:0.85rem;">3</div>
                        <h6 class="fw-bold mb-1" style="font-size: 0.8rem;">Nhận Sách & Đọc</h6>
                        <p class="text-muted mb-0" style="font-size: 0.7rem;">Đến thư viện nhận sách.</p>
                    </div>
                </div>
                <div class="col-6 col-md-3">
                    <div class="text-center p-2 bg-white border rounded-3 h-100">
                        <div class="mx-auto mb-2 d-flex align-items-center justify-content-center"
                             style="width:30px;height:30px;border-radius:50%;background:#007bff;color:white;font-weight:bold;font-size:0.85rem;">4</div>
                        <h6 class="fw-bold mb-1" style="font-size: 0.8rem;">Trả Sách & Đánh Giá</h6>
                        <p class="text-muted mb-0" style="font-size: 0.7rem;">Hoàn tất và đánh giá.</p>
                    </div>
                </div>
            </div>
        </div>
    </section>
    <%-- ================= MODAL TÌM KIẾM AI ================= --%>
    <div class="modal fade" id="aiSearchModal" tabindex="-1" aria-labelledby="aiSearchModalLabel" aria-hidden="true">
        <div class="modal-dialog modal-dialog-centered">
            <div class="modal-content">
                <div class="modal-header bg-primary text-white">
                    <h5 class="modal-title" id="aiSearchModalLabel">
                        <i class="fas fa-robot me-2"></i>Tìm kiếm AI thông minh
                    </h5>
                    <button type="button" class="btn-close btn-close-white" data-bs-dismiss="modal"></button>
                </div>
                <div class="modal-body">
                    <%-- Input tìm kiếm AI --%>
                    <div class="input-group mb-3">
                        <span class="input-group-text"><i class="fas fa-magic text-success"></i></span>
                        <input type="text" id="aiSearchInput" class="form-control"
                               placeholder="Ví dụ: Tìm sách về phát triển bản thân cho người mới...">
                        <button class="btn btn-success" onclick="performAISearch()">
                            <i class="fas fa-search"></i> Tìm AI
                        </button>
                    </div>

                    <%-- Kết quả tìm kiếm AI --%>
                    <div id="aiSearchResults" class="mb-3" style="max-height: 300px; overflow-y: auto;"></div>

                    <%-- Lịch sử tìm kiếm AI --%>
                    <div class="border-top pt-3">
                        <h6 class="fw-bold text-muted mb-2">
                            <i class="fas fa-history me-1"></i> Lịch sử tìm kiếm AI
                        </h6>
                        <div id="aiSearchHistory" style="max-height: 200px; overflow-y: auto;">
                            <c:choose>
                                <c:when test="${not empty sessionScope.aiSearchHistory}">
                                    <c:forEach items="${sessionScope.aiSearchHistory}" var="history">
                                        <div class="d-flex justify-content-between align-items-center p-2 border-bottom">
                                            <span class="small">${history}</span>
                                            <a href="${pageContext.request.contextPath}/book/list?keyword=${history}"
                                               class="btn btn-sm btn-outline-primary rounded-pill px-2 py-0" style="font-size: 0.7rem;">
                                                Tìm lại
                                            </a>
                                        </div>
                                    </c:forEach>
                                </c:when>
                                <c:otherwise>
                                    <p class="text-muted small mb-0">Chưa có lịch sử tìm kiếm AI.</p>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>
                </div>
                <div class="modal-footer">
                    <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Đóng</button>
                </div>
            </div>
        </div>
    </div>
    <%@ include file="common/footer.jsp" %>
    <%@ include file="ai/chatbot-widget.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/main.js"></script>
    <script src="${pageContext.request.contextPath}/assets/js/chatbot.js"></script>
    <script>
        // Hàm tìm kiếm AI
        async function performAISearch() {
            const query = document.getElementById('aiSearchInput').value.trim();
            const resultsDiv = document.getElementById('aiSearchResults');

            if (!query) {
                alert('Vui lòng nhập câu hỏi tìm kiếm');
                return;
            }

            // Hiển thị loading
            resultsDiv.innerHTML = '<div class="text-center py-3"><div class="spinner-border text-success" role="status"></div><p class="mt-2 small">AI đang tìm kiếm...</p></div>';

            try {
                const contextPath = '${pageContext.request.contextPath}';
                const response = await fetch(contextPath + '/api/ai-search', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    body: JSON.stringify({ query: query })
                });

                const data = await response.json();

                if (data.success && data.results && data.results.length > 0) {
                    let html = '<div class="vstack gap-2">';

                    data.results.forEach(result => {
                        html += `
                            <div class="d-flex align-items-center gap-2 p-2 border rounded-3">
                                <div class="flex-grow-1 min-width-0">
                                    <div class="fw-bold text-dark text-truncate" style="font-size: 0.85rem;">${result.title}</div>
                                    <small class="text-muted">${result.author}</small>
                                    <div class="text-muted" style="font-size: 0.7rem;">
                                        <i class="fas fa-info-circle"></i> ${result.reason}
                                    </div>
                                </div>
                                <a href="${contextPath}/book/detail?id=${result.bookId}"
                                   class="btn btn-sm btn-primary rounded-pill px-3">Xem</a>
                            </div>
                        `;
                    });

                    html += '</div>';
                    resultsDiv.innerHTML = html;

                    // Lưu vào lịch sử (localStorage)
                    saveAISearchHistory(query);
                } else {
                    resultsDiv.innerHTML = '<div class="alert alert-info small">' +
                        (data.message || 'Không tìm thấy kết quả phù hợp') + '</div>';
                }
            } catch (error) {
                console.error('Error:', error);
                resultsDiv.innerHTML = '<div class="alert alert-danger small">Lỗi khi tìm kiếm AI. Vui lòng thử lại.</div>';
            }
        }

        // Lưu lịch sử tìm kiếm AI vào localStorage
        function saveAISearchHistory(query) {
            let history = JSON.parse(localStorage.getItem('aiSearchHistory') || '[]');

            // Xóa query trùng lặp
            history = history.filter(item => item !== query);

            // Thêm vào đầu
            history.unshift(query);

            // Giới hạn 10 mục
            if (history.length > 10) {
                history = history.slice(0, 10);
            }

            localStorage.setItem('aiSearchHistory', JSON.stringify(history));
            displayAISearchHistory();
        }

        // Hiển thị lịch sử tìm kiếm AI
        function displayAISearchHistory() {
            const historyDiv = document.getElementById('aiSearchHistory');
            const history = JSON.parse(localStorage.getItem('aiSearchHistory') || '[]');

            if (history.length > 0) {
                let html = '';
                history.forEach(item => {
                    html += `
                        <div class="d-flex justify-content-between align-items-center p-2 border-bottom">
                            <span class="small">${item}</span>
                            <button class="btn btn-sm btn-outline-primary rounded-pill px-2 py-0"
                                    style="font-size: 0.7rem;"
                                    onclick="document.getElementById('aiSearchInput').value='${item}'; performAISearch();">
                                Tìm lại
                            </button>
                        </div>
                    `;
                });
                historyDiv.innerHTML = html;
            } else {
                historyDiv.innerHTML = '<p class="text-muted small mb-0">Chưa có lịch sử tìm kiếm AI.</p>';
            }
        }

        // Hiển thị lịch sử khi mở modal
        document.addEventListener('DOMContentLoaded', function() {
            displayAISearchHistory();

            // Enter key trong input AI
            document.getElementById('aiSearchInput')?.addEventListener('keypress', function(e) {
                if (e.key === 'Enter') {
                    e.preventDefault();
                    performAISearch();
                }
            });
        });
    </script>
</body>
</html>