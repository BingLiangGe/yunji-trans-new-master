package acheng1314.cn.util;

import acheng1314.cn.model.IpAddressResponse;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;

import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Objects;

/**
 * @Title: IP转换为详细地址
 * @Author: X-TAN
 * @Date: 2020/6/16 17:42
 */
public class IpAddressUtil {

    //{"status":"success",
    // "country":"中国","countryCode":"CN",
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
     * 国际版IP-API
     *
     * @param ip ip地址
     * @return
     */
    public static IpAddressResponse ipApi(String ip) {
        String execute = OkUtil.instance(String.format("http://208.95.112.1/json/%s?lang=zh-CN", ip))
                .method(HttpMethod.GET)
                .execute();
        if (StringUtils.isBlank(execute)) {
            return IpAddressResponse.fail();
        }
        JSONObject jsonObject = JSON.parseObject(execute);
        if (!"SUCCESS".equals(jsonObject.getString("status").toUpperCase())) {
            return IpAddressResponse.fail(jsonObject.getString("message"));
        }
        String country = jsonObject.getString("country");
        String provName = jsonObject.getString("regionName");
        String city = jsonObject.getString("city");
        String countryCode = jsonObject.getString("countryCode");

        String china = "中国";
        String chinaCode = "CN";

        if (china.equals(country) && !provName.contains("省") && !provName.contains("市")) {
            provName = provName.concat("省");
        } else if ("台湾".equals(country)) {
            provName = country.concat("省");
            country = china;
            countryCode = chinaCode;
        } else if ("香港".equals(country)) {
            provName = country;
            country = china;
            countryCode = chinaCode;
        } else if ("澳门".equals(country)) {
            provName = country;
            country = china;
            countryCode = chinaCode;
        }

        //有些省份没有名称，用市级名称替代
        if (StringUtils.isBlank(provName)){
            provName = city;
        }else if (StringUtils.isBlank(city)){
            city = provName;
        }

        return IpAddressResponse.builder()
                .status(Boolean.TRUE)
                .lat(jsonObject.getString("lat"))
                .lon(jsonObject.getString("lon"))
                .countryName(country)
                .countryCode(countryCode)
                .ProvName(provName)
                .cityName(city)
                .build();
    }

    /**
     * 百度ip归属地查询
     *
     * @param ip ip地址
     * @return
     */
    public static IpAddressResponse baidu(String ip) {
        String ak = "fTI9lakMzv3dWCV0RSNWdjtP0oXEioGm";
        String execute = OkUtil.instance(String.format("http://api.map.baidu.com/location/ip?ak=%s&ip=%s&coor=bd09ll", ak, ip))
                .method(HttpMethod.GET)
                .execute();
        if (StringUtils.isBlank(execute)) {
            return IpAddressResponse.fail();
        }
        JSONObject jsonObject = JSON.parseObject(execute);
        if (0 != jsonObject.getInteger("status")) {
            return IpAddressResponse.fail(jsonObject.getString("message"));
        }
        JSONObject content = jsonObject.getJSONObject("content");
        JSONObject point = content.getJSONObject("point");
        JSONObject detail = content.getJSONObject("address_detail");
        return IpAddressResponse.builder()
                .status(Boolean.TRUE)
                .lon(point.getString("x"))
                .lat(point.getString("y"))
                .countryName("中国")
                .cityName(detail.getString("city"))
                .ProvName(detail.getString("province"))
                .build();
    }

    /**
     * 获取用户真实IP地址，不使用request.getRemoteAddr();的原因是有可能用户使用了代理软件方式避免真实IP地址,
     * <p>
     * 可是，如果通过了多级反向代理的话，X-Forwarded-For的值并不止一个，而是一串IP值，究竟哪个才是真正的用户端的真实IP呢？
     * 答案是取X-Forwarded-For中第一个非unknown的有效IP字符串。
     * <p>
     * 如：X-Forwarded-For：192.168.1.110, 192.168.1.120, 192.168.1.130,
     * 192.168.1.100
     * <p>
     * 用户真实IP为： 192.168.1.110
     *
     * @param request
     * @return
     */
    public static String getIpAddress(HttpServletRequest request) {
        String ip = request.getHeader("x-forwarded-for");
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_CLIENT_IP");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("HTTP_X_FORWARDED_FOR");
        }
        if (ip == null || ip.length() == 0 || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }

    public static void main(String[] args) {
        System.out.println(JSON.toJSONString(ipApi("67.220.91.30")));
    }

}
