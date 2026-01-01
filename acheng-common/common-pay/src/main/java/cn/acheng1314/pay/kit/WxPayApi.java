package cn.acheng1314.pay.kit;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.pay.enums.WxApiTypeEnum;
import cn.acheng1314.pay.enums.WxDomainEnum;
import cn.acheng1314.pay.utils.HttpKit;
import cn.hutool.core.util.StrUtil;

import java.io.InputStream;
import java.util.Map;

public class WxPayApi {

    private WxPayApi() {
    }

    /**
     * 获取接口请求的 URL
     *
     * @param wxApiTypeEnum {@link WxApiTypeEnum} 支付 API 接口枚举
     * @return {@link String} 返回完整的接口请求URL
     */
    public static String getReqUrl(WxApiTypeEnum wxApiTypeEnum) {
        return getReqUrl(wxApiTypeEnum, null, false);
    }

    /**
     * 获取接口请求的 URL
     *
     * @param wxApiTypeEnum {@link WxApiTypeEnum} 支付 API 接口枚举
     * @param isSandBox 是否是沙箱环境
     * @return {@link String} 返回完整的接口请求URL
     */
    public static String getReqUrl(WxApiTypeEnum wxApiTypeEnum, boolean isSandBox) {
        return getReqUrl(wxApiTypeEnum, null, isSandBox);
    }

    /**
     * 获取接口请求的 URL
     *
     * @param wxApiTypeEnum {@link WxApiTypeEnum} 支付 API 接口枚举
     * @param wxDomainEnum  {@link WxDomainEnum} 支付 API 接口域名枚举
     * @param isSandBox 是否是沙箱环境
     * @return {@link String} 返回完整的接口请求URL
     */
    public static String getReqUrl(WxApiTypeEnum wxApiTypeEnum, WxDomainEnum wxDomainEnum, boolean isSandBox) {
        if (wxDomainEnum == null) {
            wxDomainEnum = WxDomainEnum.CHINA;
        }
        return wxDomainEnum.getType()
                .concat(isSandBox ? WxApiTypeEnum.SAND_BOX_NEW.getType() : "")
                .concat(wxApiTypeEnum.getType());
    }

    /**
     * 发起请求
     *
     * @param apiUrl 接口 URL
     *               通过 {@link WxPayApi#getReqUrl(WxApiTypeEnum)}
     *               或者 {@link WxPayApi#getReqUrl(WxApiTypeEnum, WxDomainEnum, boolean)} 来获取
     * @param params 接口请求参数
     * @return {@link String} 请求返回的结果
     */
    public static String execution(String apiUrl, Map<String, String> params) {
        return doPost(apiUrl, params);
    }

    /**
     * 发起请求
     *
     * @param apiUrl 接口 URL
     *               通过 {@link WxPayApi#getReqUrl(WxApiTypeEnum)}
     *               或者 {@link WxPayApi#getReqUrl(WxApiTypeEnum, WxDomainEnum, boolean)} 来获取
     * @param params 接口请求参数
     * @return {@link String} 请求返回的结果
     */
    public static String executionByGet(String apiUrl, Map<String, Object> params) {
        return doGet(apiUrl, params);
    }

    /**
     * 发起请求
     *
     * @param apiUrl   接口 URL
     *                 通过 {@link WxPayApi#getReqUrl(WxApiTypeEnum)}
     *                 或者 {@link WxPayApi#getReqUrl(WxApiTypeEnum, WxDomainEnum, boolean)} 来获取
     * @param params   接口请求参数
     * @param certPath 证书文件目录
     * @param certPass 证书密码
     * @return {@link String} 请求返回的结果
     */
    public static String execution(String apiUrl, Map<String, String> params, String certPath, String certPass) {
        return doPostSSL(apiUrl, params, certPath, certPass);
    }

    /**
     * 统一下单
     *
     * @param isSandbox 是否是沙盒环境
     * @param params    请求参数
     * @return {@link String} 请求返回的结果
     */
    public static String pushOrder(boolean isSandbox, Map<String, String> params) {
        return pushOrder(isSandbox, null, params);
    }

    /**
     * 统一下单
     *
     * @param isSandbox 是否是沙盒环境
     * @param wxDomainEnum  {@link WxDomainEnum} 支付 API 接口域名枚举
     * @param params    请求参数
     * @return {@link String} 请求返回的结果
     */
    public static String pushOrder(boolean isSandbox, WxDomainEnum wxDomainEnum, Map<String, String> params) {
        return execution(getReqUrl(WxApiTypeEnum.UNIFIED_ORDER, wxDomainEnum, isSandbox), params);
    }

    public static String doGet(String url, Map<String, Object> params) {
        return HttpKit.getDelegate().get(url, params);
    }

    public static String doPost(String url, Map<String, String> params) {
        return OkUtil.instance(url)
                .method(HttpMethod.POST)
                .contentType("text/xml")
                .body(StrUtil.bytes(WxPayKit.toXml(params), "UTF-8"))
                .execute();
//        return HttpKit.getDelegate().post(url, WxPayKit.toXml(params));
    }

    public static String doPostSSL(String url, Map<String, String> params, String certPath, String certPass) {
        return HttpKit.getDelegate().post(url, WxPayKit.toXml(params), certPath, certPass);
    }

    public static String doPostSSL(String url, Map<String, String> params, InputStream certFile, String certPass) {
        return HttpKit.getDelegate().post(url, WxPayKit.toXml(params), certFile, certPass);
    }

}
