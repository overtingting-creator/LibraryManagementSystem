<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Báo cáo thống kê - Thư viện</title>

    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/css/bootstrap.min.css" rel="stylesheet">
    <link href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css" rel="stylesheet">
</head>
<body>
    <%@ include file="../common/header.jsp" %>

    <div class="container py-5">
        <h2 class="mb-4">Báo cáo thống kê</h2>

        <div class="row">
            <div class="col-md-4 mb-4">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0">Tổng quan</h5>
                    </div>
                    <div class="card-body">
                        <table class="table">
                            <tbody>
                                <tr>
                                    <td>Tổng số sách</td>
                                    <td class="text-end"><strong>${stats.totalBooks}</strong></td>
                                </tr>
                                <tr>
                                    <td>Sách có sẵn</td>
                                    <td class="text-end"><strong>${stats.availableBooks}</strong></td>
                                </tr>
                                <tr>
                                    <td>Sách đang mượn</td>
                                    <td class="text-end"><strong>${stats.borrowedBooks}</strong></td>
                                </tr>
                                <tr>
                                    <td>Tổng người dùng</td>
                                    <td class="text-end"><strong>${stats.totalUsers}</strong></td>
                                </tr>
                                <tr>
                                    <td>Tổng phí phạt</td>
                                    <td class="text-end"><strong>${stats.totalFines} ₫</strong></td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>
            </div>

            <div class="col-md-8 mb-4">
                <div class="card">
                    <div class="card-header">
                        <h5 class="mb-0">Biểu đồ thống kê</h5>
                    </div>
                    <div class="card-body">
                        <canvas id="statsChart"></canvas>
                    </div>
                </div>
            </div>
        </div>
    </div>

    <%@ include file="../common/footer.jsp" %>

    <script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.0/dist/js/bootstrap.bundle.min.js"></script>
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
    <script>
        // Tạo biểu đồ thống kê
        const ctx = document.getElementById('statsChart').getContext('2d');
        new Chart(ctx, {
            type: 'bar',
            data: {
                labels: ['Tổng sách', 'Có sẵn', 'Đang mượn', 'Người dùng'],
                datasets: [{
                    label: 'Thống kê thư viện',
                    data: [
                        ${stats.totalBooks},
                        ${stats.availableBooks},
                        ${stats.borrowedBooks},
                        ${stats.totalUsers}
                    ],
                    backgroundColor: [
                        'rgba(54, 162, 235, 0.5)',
                        'rgba(75, 192, 192, 0.5)',
                        'rgba(255, 206, 86, 0.5)',
                        'rgba(153, 102, 255, 0.5)'
                    ],
                    borderColor: [
                        'rgba(54, 162, 235, 1)',
                        'rgba(75, 192, 192, 1)',
                        'rgba(255, 206, 86, 1)',
                        'rgba(153, 102, 255, 1)'
                    ],
                    borderWidth: 1
                }]
            },
            options: {
                responsive: true,
                scales: {
                    y: {
                        beginAtZero: true
                    }
                }
            }
        });
    </script>
</body>
</html>