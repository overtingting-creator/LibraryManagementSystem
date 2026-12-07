package com.library.listener;

import com.library.util.DBConnectionUtil;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@WebListener
public class AppContextListener implements ServletContextListener {
    private static final Logger logger = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("Application starting...");

        // Không test database connection ở đây để tránh crash
        // Database sẽ được khởi tạo khi cần thiết

        logger.info("Application started successfully");
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("Application shutting down...");

        // Close database connection pool
        DBConnectionUtil.closeDataSource();

        logger.info("Application shutdown complete");
    }
}