<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cài đặt Trang chủ (Slide & Popup) - Quản lý Thư viện</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
    <link href="${pageContext.request.contextPath}/assets/css/style.css" rel="stylesheet">
    <style>
        .setting-card {
            border: none;
            border-radius: 12px;
            box-shadow: 0 5px 15px rgba(0,0,0,0.06);
            transition: transform 0.2s;
        }
        .slide-preview-box {
            padding: 20px;
            border-radius: 10px;
            color: white;
            min-height: 120px;
            display: flex;
            flex-direction: column;
            justify-content: center;
        }
        .form-switch .form-check-input {
            width: 3em;
            height: 1.5em;
        }
    </style>
</head>
<body class="bg-light">
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <div class="d-flex justify-content-between align-items-center mb-4">
            <div>
                <h2 class="fw-bold mb-1"><i class="fas fa-sliders-h text-primary me-2"></i>Quản trị Trang Chủ</h2>
                <p class="text-muted mb-0">Cấu hình Popup thông báo tự động và quản lý Slider Banner hiển thị trên trang chủ</p>
            </div>
            <a href="${pageContext.request.contextPath}/home" target="_blank" class="btn btn-outline-primary">
                <i class="fas fa-external-link-alt me-1"></i> Xem Trang Chủ
            </a>
        </div>

        <!-- Thông báo kết quả -->
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="alert alert-success alert-dismissible fade show" role="alert">
                <i class="fas fa-check-circle me-2"></i>${sessionScope.successMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="successMessage" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="alert alert-danger alert-dismissible fade show" role="alert">
                <i class="fas fa-exclamation-triangle me-2"></i>${sessionScope.errorMessage}
                <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
            </div>
            <c:remove var="errorMessage" scope="session"/>
        </c:if>

        <div class="row g-4">
            <!-- CẤU HÌNH POPUP THÔNG BÁO -->
            <div class="col-lg-5">
                <div class="card setting-card h-100">
                    <div class="card-header bg-white py-3 border-bottom">
                        <div class="d-flex align-items-center justify-content-between">
                            <h5 class="fw-bold mb-0 text-dark">
                                <i class="fas fa-bell text-warning me-2"></i>Popup Thông Báo
                            </h5>
                            <span class="badge ${config.popup.enabled ? 'bg-success' : 'bg-secondary'}">
                                ${config.popup.enabled ? 'Đang Bật' : 'Đang Tắt'}
                            </span>
                        </div>
                    </div>
                    <div class="card-body p-4">
                        <form action="${pageContext.request.contextPath}/admin/home-settings" method="POST">
                            <input type="hidden" name="action" value="updatePopup">

                            <!-- Bật / Tắt Popup -->
                            <div class="form-check form-switch mb-4 p-3 bg-light rounded-3 border">
                                <input class="form-check-input ms-0 me-3" type="checkbox" id="popupEnabled"
                                       name="popupEnabled" ${config.popup.enabled ? 'checked' : ''}>
                                <label class="form-check-label fw-bold" for="popupEnabled">
                                    Kích hoạt Popup khi vào trang
                                    <small class="d-block text-muted fw-normal">Hiển thị hộp thoại nổi thông báo tự động khi khách vào trang chủ</small>
                                </label>
                            </div>

                            <!-- Thời gian hiển thị (Delay) -->
                            <div class="mb-3">
                                <label for="popupDelay" class="form-label fw-semibold">
                                    <i class="fas fa-stopwatch me-1 text-primary"></i> Thời gian trễ hiển thị (Giây)
                                </label>
                                <input type="number" class="form-control" id="popupDelay" name="popupDelay"
                                       value="${config.popup.delaySeconds}" min="0" max="60" required>
                                <small class="text-muted">Nhập 0 để hiện ngay tức thì khi tải trang xong, hoặc 2-3 giây để tăng tính tự nhiên.</small>
                            </div>

                            <!-- Huy hiệu / Badge -->
                            <div class="mb-3">
                                <label for="popupBadge" class="form-label fw-semibold">Huy hiệu góc trên (Badge)</label>
                                <input type="text" class="form-control" id="popupBadge" name="popupBadge"
                                       value="${config.popup.badge}" placeholder="VD: Thông báo mới, Ưu đãi tuần này...">
                            </div>

                            <!-- Tiêu đề popup -->
                            <div class="mb-3">
                                <label for="popupTitle" class="form-label fw-semibold">Tiêu đề thông báo *</label>
                                <input type="text" class="form-control" id="popupTitle" name="popupTitle"
                                       value="${config.popup.title}" required placeholder="Tiêu đề popup nổi bật">
                            </div>

                            <!-- Nội dung popup -->
                            <div class="mb-3">
                                <label for="popupMessage" class="form-label fw-semibold">Nội dung thông báo *</label>
                                <textarea class="form-control" id="popupMessage" name="popupMessage" rows="4"
                                          required placeholder="Nội dung chi tiết thông báo gửi đến độc giả...">${config.popup.message}</textarea>
                            </div>

                            <div class="row g-2 mb-4">
                                <div class="col-sm-6">
                                    <label for="popupButtonText" class="form-label fw-semibold">Chữ nút bấm</label>
                                    <input type="text" class="form-control" id="popupButtonText" name="popupButtonText"
                                           value="${config.popup.buttonText}" placeholder="Khám phá ngay">
                                </div>
                                <div class="col-sm-6">
                                    <label for="popupButtonUrl" class="form-label fw-semibold">Đường dẫn nút</label>
                                    <input type="text" class="form-control" id="popupButtonUrl" name="popupButtonUrl"
                                           value="${config.popup.buttonUrl}" placeholder="/book/list">
                                </div>
                            </div>

                            <button type="submit" class="btn btn-primary w-100 py-2 fw-bold">
                                <i class="fas fa-save me-2"></i> Lưu Cấu Hình Popup
                            </button>
                        </form>
                    </div>
                </div>
            </div>

            <!-- CẤU HÌNH SLIDER TRANG CHỦ -->
            <div class="col-lg-7">
                <div class="card setting-card">
                    <div class="card-header bg-white py-3 border-bottom d-flex justify-content-between align-items-center">
                        <div>
                            <h5 class="fw-bold mb-0 text-dark">
                                <i class="fas fa-images text-primary me-2"></i>Danh Sách Slider Banner
                            </h5>
                            <small class="text-muted">Các slide sẽ tự động trình chiếu trên đỉnh trang chủ</small>
                        </div>
                        <button class="btn btn-success btn-sm fw-bold" data-bs-toggle="modal" data-bs-target="#slideModal" onclick="prepareAddSlide()">
                            <i class="fas fa-plus me-1"></i> Thêm Slide Mới
                        </button>
                    </div>
                    <div class="card-body p-4">
                        <c:choose>
                            <c:when test="${not empty config.slides}">
                                <div class="vstack gap-3">
                                    <c:forEach items="${config.slides}" var="slide" varStatus="loop">
                                        <div class="p-3 border rounded-3 bg-white shadow-sm">
                                            <div class="d-flex flex-column flex-md-row justify-content-between align-items-md-center gap-3">
                                                <div class="d-flex align-items-center gap-3">
                                                    <div style="width: 50px; height: 50px; border-radius: 10px; background: ${slide.gradient}; display: flex; align-items: center; justify-content: center; color: white; font-size: 1.5rem; flex-shrink: 0;">
                                                        <i class="${slide.icon}"></i>
                                                    </div>
                                                    <div>
                                                        <div class="d-flex align-items-center gap-2">
                                                            <h6 class="fw-bold mb-0 text-dark">${slide.title}</h6>
                                                            <span class="badge ${slide.active ? 'bg-success' : 'bg-secondary'}">
                                                                ${slide.active ? 'Hiển thị' : 'Ẩn'}
                                                            </span>
                                                        </div>
                                                        <p class="text-muted small mb-1">${slide.subtitle} - <span class="badge bg-light text-dark border">${slide.badge}</span></p>
                                                        <p class="text-secondary small mb-0 text-truncate" style="max-width: 320px;">${slide.description}</p>
                                                    </div>
                                                </div>

                                                <div class="d-flex align-items-center gap-2 justify-content-end">
                                                    <!-- Toggle Active -->
                                                    <form action="${pageContext.request.contextPath}/admin/home-settings" method="POST" class="d-inline">
                                                        <input type="hidden" name="action" value="toggleSlide">
                                                        <input type="hidden" name="slideId" value="${slide.id}">
                                                        <button type="submit" class="btn btn-sm ${slide.active ? 'btn-outline-warning' : 'btn-outline-success'}" title="${slide.active ? 'Tạm ẩn' : 'Bật hiển thị'}">
                                                            <i class="fas ${slide.active ? 'fa-eye-slash' : 'fa-eye'}"></i>
                                                        </button>
                                                    </form>

                                                    <!-- Edit Slide -->
                                                    <button type="button" class="btn btn-sm btn-outline-primary" onclick='prepareEditSlide(${loop.index})'>
                                                        <i class="fas fa-edit"></i>
                                                    </button>

                                                    <!-- Delete Slide -->
                                                    <form action="${pageContext.request.contextPath}/admin/home-settings" method="POST" class="d-inline" onsubmit="return confirm('Bạn có chắc muốn xóa slide này?');">
                                                        <input type="hidden" name="action" value="deleteSlide">
                                                        <input type="hidden" name="slideId" value="${slide.id}">
                                                        <button type="submit" class="btn btn-sm btn-outline-danger">
                                                            <i class="fas fa-trash"></i>
                                                        </button>
                                                    </form>
                                                </div>
                                            </div>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:when>
                            <c:otherwise>
                                <div class="text-center py-5 text-muted">
                                    <i class="fas fa-images fa-3x mb-3 text-secondary"></i>
                                    <p>Chưa có slide nào. Hãy nhấn "Thêm Slide Mới" để tạo.</p>
                                </div>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <!-- MODAL THÊM / SỬA SLIDE -->
    <div class="modal fade" id="slideModal" tabindex="-1" aria-hidden="true">
        <div class="modal-dialog modal-lg">
            <div class="modal-content">
                <form action="${pageContext.request.contextPath}/admin/home-settings" method="POST">
                    <input type="hidden" name="action" value="saveSlide">
                    <input type="hidden" id="modalSlideId" name="slideId" value="">

                    <div class="modal-header">
                        <h5 class="modal-title fw-bold" id="modalTitle">Thêm Slide Mới</h5>
                        <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body p-4">
                        <div class="row g-3">
                            <div class="col-md-8">
                                <label for="modalSlideTitle" class="form-label fw-semibold">Tiêu đề chính *</label>
                                <input type="text" class="form-control" id="modalSlideTitle" name="slideTitle" required>
                            </div>
                            <div class="col-md-4">
                                <label for="modalSlideBadge" class="form-label fw-semibold">Huy hiệu (Badge)</label>
                                <input type="text" class="form-control" id="modalSlideBadge" name="slideBadge" placeholder="VD: Trợ lý AI 2.0">
                            </div>

                            <div class="col-12">
                                <label for="modalSlideSubtitle" class="form-label fw-semibold">Phụ đề (Subtitle)</label>
                                <input type="text" class="form-control" id="modalSlideSubtitle" name="slideSubtitle" placeholder="Khám phá tri thức tương lai...">
                            </div>

                            <div class="col-12">
                                <label for="modalSlideDescription" class="form-label fw-semibold">Mô tả chi tiết *</label>
                                <textarea class="form-control" id="modalSlideDescription" name="slideDescription" rows="3" required></textarea>
                            </div>

                            <div class="col-md-6">
                                <label for="modalSlideButtonText" class="form-label fw-semibold">Tên nút bấm (CTA)</label>
                                <input type="text" class="form-control" id="modalSlideButtonText" name="slideButtonText" placeholder="Khám phá ngay">
                            </div>
                            <div class="col-md-6">
                                <label for="modalSlideButtonUrl" class="form-label fw-semibold">Đường dẫn khi click</label>
                                <input type="text" class="form-control" id="modalSlideButtonUrl" name="slideButtonUrl" placeholder="/book/list">
                            </div>

                            <div class="col-md-6">
                                <label for="modalSlideIcon" class="form-label fw-semibold">Icon FontAwesome</label>
                                <input type="text" class="form-control" id="modalSlideIcon" name="slideIcon" placeholder="fas fa-brain">
                            </div>
                            <div class="col-md-6">
                                <label for="modalSlideGradient" class="form-label fw-semibold">Màu nền Gradient (CSS)</label>
                                <input type="text" class="form-control" id="modalSlideGradient" name="slideGradient" placeholder="linear-gradient(135deg, #1e3c72 0%, #2a5298 100%)">
                            </div>

                            <div class="col-12">
                                <div class="form-check form-switch mt-2">
                                    <input class="form-check-input" type="checkbox" id="modalSlideActive" name="slideActive" checked>
                                    <label class="form-check-label fw-semibold" for="modalSlideActive">Kích hoạt hiển thị slide này</label>
                                </div>
                            </div>
                        </div>
                    </div>
                    <div class="modal-footer">
                        <button type="button" class="btn btn-secondary" data-bs-dismiss="modal">Hủy</button>
                        <button type="submit" class="btn btn-primary fw-bold"><i class="fas fa-save me-1"></i> Lưu Slide</button>
                    </div>
                </form>
            </div>
        </div>
    </div>

    <%@ include file="../common/footer.jsp" %>
    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>

    <script>
        // Dữ liệu các slide từ server
        const slidesData = [
            <c:forEach items="${config.slides}" var="s" varStatus="loop">
                {
                    id: "${s.id}",
                    title: `${s.title}`,
                    subtitle: `${s.subtitle}`,
                    description: `${s.description}`,
                    buttonText: `${s.buttonText}`,
                    buttonUrl: `${s.buttonUrl}`,
                    badge: `${s.badge}`,
                    gradient: `${s.gradient}`,
                    icon: `${s.icon}`,
                    active: ${s.active}
                }${!loop.last ? ',' : ''}
            </c:forEach>
        ];

        function prepareAddSlide() {
            document.getElementById('modalTitle').innerText = 'Thêm Slide Mới';
            document.getElementById('modalSlideId').value = '';
            document.getElementById('modalSlideTitle').value = '';
            document.getElementById('modalSlideSubtitle').value = '';
            document.getElementById('modalSlideBadge').value = 'Mới nhất';
            document.getElementById('modalSlideDescription').value = '';
            document.getElementById('modalSlideButtonText').value = 'Xem thêm';
            document.getElementById('modalSlideButtonUrl').value = '/book/list';
            document.getElementById('modalSlideIcon').value = 'fas fa-book';
            document.getElementById('modalSlideGradient').value = 'linear-gradient(135deg, #1e3c72 0%, #2a5298 100%)';
            document.getElementById('modalSlideActive').checked = true;
        }

        function prepareEditSlide(index) {
            const slide = slidesData[index];
            if (!slide) return;

            document.getElementById('modalTitle').innerText = 'Chỉnh Sửa Slide';
            document.getElementById('modalSlideId').value = slide.id;
            document.getElementById('modalSlideTitle').value = slide.title;
            document.getElementById('modalSlideSubtitle').value = slide.subtitle;
            document.getElementById('modalSlideBadge').value = slide.badge;
            document.getElementById('modalSlideDescription').value = slide.description;
            document.getElementById('modalSlideButtonText').value = slide.buttonText;
            document.getElementById('modalSlideButtonUrl').value = slide.buttonUrl;
            document.getElementById('modalSlideIcon').value = slide.icon;
            document.getElementById('modalSlideGradient').value = slide.gradient;
            document.getElementById('modalSlideActive').checked = slide.active;

            const modal = new bootstrap.Modal(document.getElementById('slideModal'));
            modal.show();
        }
    </script>
</body>
</html>
