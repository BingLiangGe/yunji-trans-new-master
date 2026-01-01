package acheng1314.cn.model;

import lombok.Data;

import java.io.Serializable;

@Data
public class AuthSignModel implements Serializable {

    /**
     * 动态码
     */
    private String code;

    /**
     * 设备特殊码/或者是客户端类型
     */
    private String key;

    /**
     * API版本号
     */
    private String apiVersion;

    /**
     * 时间戳
     */
    private String time;

    /**
     * 商户PID
     */
    private String appId;

    /**
     * 商户id
     */
    private Integer regionId;

    /**
     * 请求网优token的实体参数
     */
    private WangYouyAuthRequest tokenModel;
}
