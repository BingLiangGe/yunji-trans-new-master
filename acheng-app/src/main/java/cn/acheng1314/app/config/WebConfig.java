package cn.acheng1314.app.config;

import cn.acheng1314.app.properties.DataSourceHikariProperties;
import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class WebConfig {

    @Autowired
    private DataSourceHikariProperties dataSourceHikariProperties;


    @Bean
    public DataSource dataSource() {
        HikariDataSource hikariDataSource = new HikariDataSource();
        hikariDataSource.setJdbcUrl(dataSourceHikariProperties.getUrl());
        hikariDataSource.setDriverClassName(dataSourceHikariProperties.getDriverClassName());
        hikariDataSource.setUsername(dataSourceHikariProperties.getUsername());
        hikariDataSource.setPassword(dataSourceHikariProperties.getPassword());
        hikariDataSource.setMaxLifetime(dataSourceHikariProperties.getHikari().getMaxLifetime());
        hikariDataSource.setAutoCommit(dataSourceHikariProperties.getHikari().getAutoCommit());
        hikariDataSource.setPoolName(dataSourceHikariProperties.getHikari().getPoolName());
        hikariDataSource.setIdleTimeout(dataSourceHikariProperties.getHikari().getIdleTimeout());
        hikariDataSource.setConnectionTestQuery(dataSourceHikariProperties.getHikari().getConnectionTestQuery());
        hikariDataSource.setMaximumPoolSize(dataSourceHikariProperties.getHikari().getMaximumPoolSize());
        hikariDataSource.setConnectionTimeout(dataSourceHikariProperties.getHikari().getConnectionTimeout());
        return hikariDataSource;
    }
}
