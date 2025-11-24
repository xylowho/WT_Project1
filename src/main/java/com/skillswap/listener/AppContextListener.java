package com.skillswap.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;
import org.flywaydb.core.Flyway;
import com.skillswap.util.DatabaseConnection;

/**
 * Simplified application context listener.
 * Database initialization and migrations have been removed so a fresh
 * database integration can be implemented later.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger logger = LoggerFactory.getLogger(AppContextListener.class);

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        logger.info("==================================================");
        logger.info("SkillSwap Application Starting...");
        logger.info("==================================================");
        try {
            // Initialize DB pool
            DatabaseConnection.initialize();
            logger.info("Database initialized; running Flyway migrations (if any)");

            try {
                Flyway flyway = Flyway.configure()
                        .dataSource(DatabaseConnection.getDataSource())
                        .load();
                flyway.migrate();
                logger.info("Flyway migrations completed");
            } catch (Exception fe) {
                logger.warn("Flyway migrations failed or none to run: {}", fe.getMessage());
            }
        } catch (Exception e) {
            logger.error("Error initializing database", e);
            throw new RuntimeException(e);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        logger.info("==================================================");
        logger.info("SkillSwap Application Shutting Down...");
        logger.info("==================================================");
        // Database shutdown removed intentionally
    }
}
