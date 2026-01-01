package cn.acheng1314.app.properties;


import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;


@Data
@Component
@ConfigurationProperties(prefix = "spring.datasource")
public class DataSourceHikariProperties {

    private String url;

    private String driverClassName;

    private String username;

    private String password;

    private Hikari hikari;
}
