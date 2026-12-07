package com.library.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.library.model.HomeConfig;
import com.library.model.HomeConfig.PopupConfig;
import com.library.model.HomeConfig.SlideItem;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class HomeConfigService {
    private static final Logger logger = LoggerFactory.getLogger(HomeConfigService.class);
    private static final String CONFIG_FILE_NAME = "home_config.json";
    private static HomeConfig cachedConfig = null;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    private Path getConfigFilePath() {
        String userHome = System.getProperty("user.home");
        Path dir = Paths.get(userHome, ".library_management");
        if (!Files.exists(dir)) {
            try {
                Files.createDirectories(dir);
            } catch (IOException e) {
                logger.warn("Could not create config directory in user home, using current directory", e);
                return Paths.get(CONFIG_FILE_NAME);
            }
        }
        return dir.resolve(CONFIG_FILE_NAME);
    }

    public synchronized HomeConfig getHomeConfig() {
        if (cachedConfig != null) {
            return cachedConfig;
        }

        Path path = getConfigFilePath();
        if (Files.exists(path)) {
            try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
                cachedConfig = gson.fromJson(reader, HomeConfig.class);
                if (cachedConfig != null) {
                    return cachedConfig;
                }
            } catch (Exception e) {
                logger.error("Error reading home config from JSON, generating defaults", e);
            }
        }

        // Tạo cấu hình mặc định phong phú
        cachedConfig = createDefaultConfig();
        saveHomeConfig(cachedConfig);
        return cachedConfig;
    }

    public synchronized boolean saveHomeConfig(HomeConfig config) {
        if (config == null) return false;
        Path path = getConfigFilePath();
        try (Writer writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
            gson.toJson(config, writer);
            cachedConfig = config;
            return true;
        } catch (IOException e) {
            logger.error("Error saving home config to " + path, e);
            return false;
        }
    }

    public synchronized boolean updatePopup(boolean enabled, int delaySeconds, String title, String message, String badge, String buttonText, String buttonUrl) {
        HomeConfig config = getHomeConfig();
        PopupConfig popup = config.getPopup();
        if (popup == null) {
            popup = new PopupConfig();
            config.setPopup(popup);
        }

        popup.setEnabled(enabled);
        popup.setDelaySeconds(Math.max(0, delaySeconds));
        popup.setTitle(title != null ? title.trim() : "");
        popup.setMessage(message != null ? message.trim() : "");
        popup.setBadge(badge != null ? badge.trim() : "Thông báo");
        popup.setButtonText(buttonText != null ? buttonText.trim() : "Xem ngay");
        popup.setButtonUrl(buttonUrl != null ? buttonUrl.trim() : "/book/list");

        return saveHomeConfig(config);
    }

    public synchronized boolean saveSlide(SlideItem slide) {
        HomeConfig config = getHomeConfig();
        List<SlideItem> slides = config.getSlides();
        if (slides == null) {
            slides = new ArrayList<>();
            config.setSlides(slides);
        }

        if (slide.getId() == null || slide.getId().trim().isEmpty()) {
            slide.setId("slide_" + System.currentTimeMillis());
            slides.add(slide);
        } else {
            boolean found = false;
            for (int i = 0; i < slides.size(); i++) {
                if (slides.get(i).getId().equals(slide.getId())) {
                    slides.set(i, slide);
                    found = true;
                    break;
                }
            }
            if (!found) {
                slides.add(slide);
            }
        }

        return saveHomeConfig(config);
    }

    public synchronized boolean deleteSlide(String slideId) {
        HomeConfig config = getHomeConfig();
        List<SlideItem> slides = config.getSlides();
        if (slides == null) return false;

        boolean removed = slides.removeIf(s -> s.getId().equals(slideId));
        if (removed) {
            return saveHomeConfig(config);
        }
        return false;
    }

    public synchronized boolean toggleSlideActive(String slideId) {
        HomeConfig config = getHomeConfig();
        List<SlideItem> slides = config.getSlides();
        if (slides == null) return false;

        for (SlideItem s : slides) {
            if (s.getId().equals(slideId)) {
                s.setActive(!s.isActive());
                return saveHomeConfig(config);
            }
        }
        return false;
    }

    private HomeConfig createDefaultConfig() {
        HomeConfig config = new HomeConfig();

        // Popup mặc định
        PopupConfig popup = new PopupConfig();
        popup.setEnabled(true);
        popup.setDelaySeconds(2);
        popup.setBadge("Ưu đãi thành viên");
        popup.setTitle("Thư Viện Số Kỷ Nguyên AI Chào Đón Bạn! 🚀");
        popup.setMessage("Trải nghiệm không gian đọc sách không giới hạn với trợ lý ảo hỗ trợ 24/7. Hàng ngàn cuốn sách bán chạy và chuyên ngành cập nhật liên tục mỗi ngày!");
        popup.setButtonText("Khám phá ngay");
        popup.setButtonUrl("/book/list");
        config.setPopup(popup);

        // Slide mẫu
        List<SlideItem> slides = new ArrayList<>();

        slides.add(new SlideItem(
                "slide_1",
                "Thư Viện Số Đỉnh Cao Cùng Trợ Lý AI",
                "Khám phá tri thức tương lai",
                "Tìm kiếm tự nhiên, gợi ý sách thông minh theo sở thích và quản lý việc mượn trả tiện lợi trong tầm tay.",
                "Khám phá kho sách",
                "/book/list",
                "Trợ lý AI 2.0",
                "linear-gradient(135deg, #1e3c72 0%, #2a5298 100%)",
                "fas fa-brain"
        ));

        slides.add(new SlideItem(
                "slide_2",
                "Mượn Sách Trực Tuyến Tiện Lợi & Nhanh Chóng",
                "Không cần xếp hàng chờ đợi",
                "Hệ thống tự động nhắc lịch trả sách, gia hạn linh hoạt và thông báo trạng thái mượn trả qua bảng điều khiển cá nhân.",
                "Xem sách sẵn có",
                "/book/list",
                "Tiện ích 24/7",
                "linear-gradient(135deg, #434343 0%, #000000 100%)",
                "fas fa-book-reader"
        ));

        slides.add(new SlideItem(
                "slide_3",
                "Hàng Ngàn Đầu Sách Đa Dạng Thể Loại",
                "Công nghệ, Kinh tế, Văn học & Kỹ năng",
                "Liên tục cập nhật các tác phẩm mới nhất trong và ngoài nước. Đánh giá và nhận xét trực tiếp cùng cộng đồng yêu sách.",
                "Xem sách mới nhất",
                "/book/list",
                "Bộ sưu tập 2026",
                "linear-gradient(135deg, #0f2027 0%, #203a43 50%, #2c5364 100%)",
                "fas fa-layer-group"
        ));

        config.setSlides(slides);
        return config;
    }
}
