package ru.rksp.shishkin_processor_service.config;

import com.clickhouse.jdbc.ClickHouseDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.SQLException;

@Configuration
public class ClickhouseJdbcConfig {

    @Bean
    public JdbcTemplate clickhouseJdbcTemplate(@Value("${clickhouse.url}") String url) throws SQLException {
        return new JdbcTemplate(new ClickHouseDataSource(url));
    }
}