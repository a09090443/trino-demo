package com.example.trinodemo.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Trino 資料庫連線配置類別
 * 負責建立和管理 Trino JDBC 連線
 */
@Configuration
public class TrinoConfig {

    @Value("${trino.jdbc.url}")
    private String trinoUrl;

    @Value("${trino.jdbc.username}")
    private String trinoUsername;

    /**
     * 建立 Trino JDBC 連線
     *
     * @return Trino 資料庫連線物件
     * @throws SQLException 當連線建立失敗時拋出
     */
    @Bean
    public Connection trinoConnection() throws SQLException {
        Properties properties = new Properties();
        properties.setProperty("user", trinoUsername);
        return DriverManager.getConnection(trinoUrl, properties);
    }
}
