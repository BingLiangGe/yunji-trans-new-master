package cn.acheng1314.app.properties;

import lombok.Data;

@Data
public class Hikari {
    private Long maxLifetime;

    private Boolean autoCommit;

    private String poolName;

    private Long idleTimeout;

    private String connectionTestQuery;

    private Integer maximumPoolSize;

    private Long connectionTimeout;
}
