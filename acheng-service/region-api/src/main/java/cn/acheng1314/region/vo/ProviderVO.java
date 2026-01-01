package cn.acheng1314.region.vo;

import java.io.Serializable;

public class ProviderVO implements Serializable {

    private ServiceProviderVO defaultServiceProvider;
    private ServiceProviderVO suggestServiceProvider;

    private Boolean isEncrypt;

    public ServiceProviderVO getDefaultServiceProvider() {
        return defaultServiceProvider;
    }

    public void setDefaultServiceProvider(ServiceProviderVO defaultServiceProvider) {
        this.defaultServiceProvider = defaultServiceProvider;
    }

    public ServiceProviderVO getSuggestServiceProvider() {
        return suggestServiceProvider;
    }

    public void setSuggestServiceProvider(ServiceProviderVO suggestServiceProvider) {
        this.suggestServiceProvider = suggestServiceProvider;
    }

    public Boolean getEncrypt() {
        return isEncrypt;
    }

    public void setEncrypt(Boolean encrypt) {
        isEncrypt = encrypt;
    }

    @Override
    public String toString() {
        return "ProviderVO{" +
                "defaultServiceProvider=" + defaultServiceProvider +
                ", suggestServiceProvider=" + suggestServiceProvider +
                ", isEncrypt=" + isEncrypt +
                '}';
    }
}
