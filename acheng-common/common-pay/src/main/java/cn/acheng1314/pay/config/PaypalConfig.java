package cn.acheng1314.pay.config;

import com.paypal.base.rest.APIContext;
import com.paypal.base.rest.OAuthTokenCredential;
import com.paypal.base.rest.PayPalRESTException;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * paypal配置参数
 */
@Component
@ConfigurationProperties(prefix = "paypal")
@Data
public class PaypalConfig {

    private String clientId;
    private String clientSecret;
    private String mode;

    @Bean
    public Map<String, String> paypalSdkConfig() {
        Map<String, String> sdkConfig = new HashMap<>();
        sdkConfig.put("mode", mode);
        return sdkConfig;
    }

//    @Bean
//    public OAuthTokenCredential authTokenCredential() {
//        return new OAuthTokenCredential(clientId, clientSecret, paypalSdkConfig());
//    }

//    @Bean
//    public APIContext apiContext() throws PayPalRESTException {
//        APIContext apiContext = new APIContext(authTokenCredential().getAccessToken());
//        apiContext.setConfigurationMap(paypalSdkConfig());
//        return apiContext;
//    }
}