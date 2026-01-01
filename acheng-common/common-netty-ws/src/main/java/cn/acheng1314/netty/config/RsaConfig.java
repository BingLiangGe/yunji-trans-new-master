package cn.acheng1314.netty.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.Serializable;

/**
 * @author fangjiawen
 * @date 2020/4/7 16:15
 * @Description: rsa配置文件信息
 */
@Data
@ConfigurationProperties("rsakey")
@Component
public class RsaConfig implements Serializable {

    /**
     * 公钥
     */
    private String publickey;

    /**
     * 私钥
     */
    private String privatekey;

}
