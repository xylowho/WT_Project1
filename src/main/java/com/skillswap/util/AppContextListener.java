package com.skillswap.util;

import javax.servlet.ServletContextEvent;
import javax.servlet.ServletContextListener;
import javax.servlet.annotation.WebListener;

/**
 * Initializes the application when the Servlet context starts.
 * Seeds test data for development/testing.
 */
@WebListener
public class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        System.out.println("SkillSwap application starting...");
        // Seed test data on startup
        DataSeeder.seedData();
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        System.out.println("SkillSwap application shutting down...");
    }
}
