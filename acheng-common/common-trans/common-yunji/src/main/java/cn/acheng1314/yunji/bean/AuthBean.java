package cn.acheng1314.yunji.bean;

import lombok.Data;

import java.io.Serializable;

@Data
public class AuthBean implements Serializable {


    /**
     * appId : 11a5734f74aeaeb0c9
     * secretKey : 9f0c146dc972ac6863139a7baf80929d
     * deviceTag : 123456789
     */

    private String appId;
    private String secretKey;

    public AuthBean(String appId, String secretKey) {
        this.appId = appId;
        this.secretKey = secretKey;
    }

    public String getAppId() {
        return appId;
    }

    public void setAppId(String appId) {
        this.appId = appId;
    }

    public String getSecretKey() {
        return secretKey;
    }

    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }


}
