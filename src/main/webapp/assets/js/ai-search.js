async function performAISearch() {
    const query = document.getElementById('aiSearchInput').value.trim();
    const resultsDiv = document.getElementById('aiSearchResults');

    if (!query) {
        alert('Vui lòng nhập câu hỏi tìm kiếm');
        return;
    }

    // Show loading
    resultsDiv.innerHTML = '<div class="text-center"><div class="spinner-border text-primary" role="status"><span class="visually-hidden">Đang tìm kiếm...</span></div><p class="mt-2">AI đang tìm kiếm...</p></div>';

    try {
        const response = await fetch('/library-management/api/ai-search', {
            method: 'POST',
            headers: {
                'Content-Type': 'application/json',
            },
            body: JSON.stringify({ query: query })
        });

        const data = await response.json();

        if (data.success && data.results && data.results.length > 0) {
            let html = '<h6 class="mb-3">Kết quả tìm kiếm AI:</h6><div class="row">';

            data.results.forEach(result => {
                html += `
                    <div class="col-md-6 mb-3">
                        <div class="card">
                            <div class="card-body">
                                <h6 class="card-title">${result.title}</h6>
                                <p class="card-text text-muted mb-1">${result.author}</p>
                                <p class="card-text">
                                    <small class="text-muted">
                                        <i class="fas fa-info-circle"></i> ${result.reason}
                                    </small>
                                </p>
                                <p class="card-text">
                                    <span class="badge ${result.availableQuantity > 0 ? 'bg-success' : 'bg-danger'}">
                                        ${result.availableQuantity > 0 ? 'Còn ' + result.availableQuantity + ' cuốn' : 'Hết sách'}
                                    </span>
                                    <span class="badge bg-info">Độ phù hợp: ${result.relevanceScore}%</span>
                                </p>
                                <a href="/library-management/book/detail?id=${result.bookId}" class="btn btn-sm btn-primary">
                                    Chi tiết
                                </a>
                            </div>
                        </div>
                    </div>
                `;
            });

            html += '</div>';
            resultsDiv.innerHTML = html;
        } else {
            resultsDiv.innerHTML = '<div class="alert alert-info">' +
                (data.message || 'Không tìm thấy kết quả phù hợp') + '</div>';
        }
    } catch (error) {
        console.error('Error:', error);
        resultsDiv.innerHTML = '<div class="alert alert-danger">Lỗi khi tìm kiếm AI. Vui lòng thử lại.</div>';
    }
}

// Add event listener for Enter key
document.getElementById('aiSearchInput')?.addEventListener('keypress', function(e) {
    if (e.key === 'Enter') {
        performAISearch();
    }
});