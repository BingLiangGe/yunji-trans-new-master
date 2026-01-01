package cn.acheng1314.pay.enums;


/**
 * <p>商户平台模式</p>
 */
public enum PayModelEnum {
    /**
     * 商户模式
     */
    BUSINESS_MODEL("BUSINESS_MODEL"),
    /**
     * 服务商模式
     */
    SERVICE_MODE("SERVICE_MODE");

    PayModelEnum(String payModel) {
        this.payModel = payModel;
    }

    /**
     * 商户模式
     */
    private final String payModel;


    public String getPayModel() {
        return payModel;
    }
}
