package com.library.util;

import java.util.List;

public class PaginationUtil {

    public static class PaginatedResult<T> {
        private final List<T> items;
        private final int currentPage;
        private final int pageSize;
        private final int totalItems;
        private final int totalPages;

        public PaginatedResult(List<T> items, int currentPage, int pageSize,
                               int totalItems, int totalPages) {
            this.items = items;
            this.currentPage = currentPage;
            this.pageSize = pageSize;
            this.totalItems = totalItems;
            this.totalPages = totalPages;
        }

        public List<T> getItems() { return items; }
        public int getCurrentPage() { return currentPage; }
        public int getPageSize() { return pageSize; }
        public int getTotalItems() { return totalItems; }
        public int getTotalPages() { return totalPages; }

        public boolean hasNext() { return currentPage < totalPages; }
        public boolean hasPrevious() { return currentPage > 1; }
        public int getNextPage() { return hasNext() ? currentPage + 1 : currentPage; }
        public int getPreviousPage() { return hasPrevious() ? currentPage - 1 : 1; }
    }

    /**
     * Calculate total pages
     */
    public static int calculateTotalPages(int totalItems, int pageSize) {
        if (pageSize <= 0) {
            return 0;
        }
        return (int) Math.ceil((double) totalItems / pageSize);
    }

    /**
     * Calculate offset for SQL query
     */
    public static int calculateOffset(int page, int pageSize) {
        if (page < 1) {
            page = 1;
        }
        return (page - 1) * pageSize;
    }

    /**
     * Normalize page number
     */
    public static int normalizePage(int page) {
        return page < 1 ? 1 : page;
    }

    /**
     * Normalize page size
     */
    public static int normalizePageSize(int pageSize) {
        if (pageSize < 1) {
            return 10;
        }
        if (pageSize > 100) {
            return 100;
        }
        return pageSize;
    }
}