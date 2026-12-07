package com.library.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class HomeConfig implements Serializable {
    private static final long serialVersionUID = 1L;

    private PopupConfig popup;
    private List<SlideItem> slides;

    public HomeConfig() {
        this.popup = new PopupConfig();
        this.slides = new ArrayList<>();
    }

    public PopupConfig getPopup() {
        return popup;
    }

    public void setPopup(PopupConfig popup) {
        this.popup = popup;
    }

    public List<SlideItem> getSlides() {
        return slides;
    }

    public void setSlides(List<SlideItem> slides) {
        this.slides = slides;
    }

    public static class PopupConfig implements Serializable {
        private static final long serialVersionUID = 1L;

        private boolean enabled = true;
        private String title = "Chào mừng bạn đến với Thư Viện Số Thông Minh!";
        private String message = "Khám phá hàng ngàn đầu sách hay cùng Trợ lý ảo AI thế hệ mới. Đăng ký ngay hôm nay để nhận quyền mượn sách không giới hạn!";
        private String badge = "Thông báo đặc biệt";
        private String buttonText = "Khám phá ngay";
        private String buttonUrl = "/book/list";
        private int delaySeconds = 2; // Thời gian hiển thị sau khi vào trang (giây)

        public PopupConfig() {}

        public boolean isEnabled() { return enabled; }
        public void setEnabled(boolean enabled) { this.enabled = enabled; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }

        public String getBadge() { return badge; }
        public void setBadge(String badge) { this.badge = badge; }

        public String getButtonText() { return buttonText; }
        public void setButtonText(String buttonText) { this.buttonText = buttonText; }

        public String getButtonUrl() { return buttonUrl; }
        public void setButtonUrl(String buttonUrl) { this.buttonUrl = buttonUrl; }

        public int getDelaySeconds() { return delaySeconds; }
        public void setDelaySeconds(int delaySeconds) { this.delaySeconds = delaySeconds; }
    }

    public static class SlideItem implements Serializable {
        private static final long serialVersionUID = 1L;

        private String id;
        private String title;
        private String subtitle;
        private String description;
        private String buttonText;
        private String buttonUrl;
        private String badge;
        private String gradient;
        private String icon;
        private boolean active = true;
        private int orderIndex = 1;

        public SlideItem() {}

        public SlideItem(String id, String title, String subtitle, String description,
                         String buttonText, String buttonUrl, String badge, String gradient, String icon) {
            this.id = id;
            this.title = title;
            this.subtitle = subtitle;
            this.description = description;
            this.buttonText = buttonText;
            this.buttonUrl = buttonUrl;
            this.badge = badge;
            this.gradient = gradient;
            this.icon = icon;
            this.active = true;
        }

        public String getId() { return id; }
        public void setId(String id) { this.id = id; }

        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }

        public String getSubtitle() { return subtitle; }
        public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        public String getButtonText() { return buttonText; }
        public void setButtonText(String buttonText) { this.buttonText = buttonText; }

        public String getButtonUrl() { return buttonUrl; }
        public void setButtonUrl(String buttonUrl) { this.buttonUrl = buttonUrl; }

        public String getBadge() { return badge; }
        public void setBadge(String badge) { this.badge = badge; }

        public String getGradient() { return gradient; }
        public void setGradient(String gradient) { this.gradient = gradient; }

        public String getIcon() { return icon; }
        public void setIcon(String icon) { this.icon = icon; }

        public boolean isActive() { return active; }
        public void setActive(boolean active) { this.active = active; }

        public int getOrderIndex() { return orderIndex; }
        public void setOrderIndex(int orderIndex) { this.orderIndex = orderIndex; }
    }
}
