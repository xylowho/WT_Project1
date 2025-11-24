package com.skillswap.util;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.sql.DataSource;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {
    private static final Logger logger = LoggerFactory.getLogger(DatabaseConnection.class);
    private static HikariDataSource dataSource;
    private static final Object LOCK = new Object();

    private DatabaseConnection() {}

    public static void initialize() {
        synchronized (LOCK) {
            if (dataSource != null) return;

            try {
                Properties props = new Properties();
                InputStream in = DatabaseConnection.class.getClassLoader().getResourceAsStream("application.properties");
                if (in != null) {
                    props.load(in);
                    in.close();
                }

                String jdbcUrl = System.getenv().getOrDefault("DB_URL", props.getProperty("db.url", "jdbc:mysql://localhost:3306/skillswap?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"));
                String user = System.getenv().getOrDefault("DB_USER", props.getProperty("db.username", "root"));
                String pass = System.getenv().getOrDefault("DB_PASS", props.getProperty("db.password", "root"));
                String driver = System.getenv().getOrDefault("DB_DRIVER", props.getProperty("db.driver", "com.mysql.cj.jdbc.Driver"));

                HikariConfig config = new HikariConfig();
                config.setJdbcUrl(jdbcUrl);
                config.setUsername(user);
                config.setPassword(pass);
                config.setDriverClassName(driver);
                config.setMaximumPoolSize(Integer.parseInt(props.getProperty("db.maxPoolSize", "10")));
                config.setMinimumIdle(Integer.parseInt(props.getProperty("db.minIdleSize", "2")));
                config.setConnectionTimeout(Long.parseLong(props.getProperty("db.connectionTimeout", "30000")));
                config.setIdleTimeout(Long.parseLong(props.getProperty("db.idleTimeout", "600000")));
                config.setMaxLifetime(Long.parseLong(props.getProperty("db.maxLifetime", "1800000")));

                dataSource = new HikariDataSource(config);
                logger.info("Database connection pool initialized successfully (url={})", jdbcUrl);
            } catch (Exception e) {
                logger.error("Failed to initialize database connection pool", e);
                throw new RuntimeException(e);
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        if (dataSource == null) initialize();
        return dataSource.getConnection();
    }

    public static DataSource getDataSource() {
        if (dataSource == null) initialize();
        return dataSource;
    }

    public static void close() {
        synchronized (LOCK) {
            if (dataSource != null) {
                try { dataSource.close(); } catch (Exception ignored) {}
                dataSource = null;
                logger.info("Database connection pool closed");
            }
        }
    }

    public static String getPoolStats() {
        if (dataSource == null) return "Pool not initialized";
        return "Active: " + dataSource.getHikariPoolMXBean().getActiveConnections() +
                ", Idle: " + dataSource.getHikariPoolMXBean().getIdleConnections() +
                ", Total: " + dataSource.getHikariPoolMXBean().getTotalConnections();
    }
}
