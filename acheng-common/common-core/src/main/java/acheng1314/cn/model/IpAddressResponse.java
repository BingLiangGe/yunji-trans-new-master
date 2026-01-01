package acheng1314.cn.model;

import lombok.Builder;
import lombok.Getter;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/16 17:46
 */
@Getter
@Builder
public class IpAddressResponse {

    //{"status":"success",
    // "country":"中国",
    // "countryCode":"CN",
    // "region":"GD",
    // "regionName":"广东",
    // "city":"深圳市",
    // "zip":"",
    // "lat":22.5333,
    // "lon":114.1333,
    // "timezone":"Asia/Shanghai",
    // "isp":"Chinanet",
    // "org":"Chinanet GD",
    // "as":"AS4134 CHINANET-BACKBONE",
    // "query":"113.88.132.36"}

    /**
     * 查询状态
     */
    private final Boolean status;

    /**
     * 查询失败返回的消息
     */
    private final String msg;

    /**
     * 国家
     */
    private final String countryName;

    /**
     * 国家code
     */
    private final String countryCode;

    /**
     * 省
     */
    private final String ProvName;

    /**
     * 市
     */
    private final String cityName;

    /**
     * 纬度
     */
    private final String lat;

    /**
     * 经度
     */
    private final String lon;

    public static IpAddressResponse fail() {
        return IpAddressResponse.builder()
                .status(Boolean.FALSE)
                .msg("访问接口连接超时")
                .build();
    }

    public static IpAddressResponse fail(String msg) {
        return IpAddressResponse.builder()
                .status(Boolean.FALSE)
                .msg(msg)
                .build();
    }
}
