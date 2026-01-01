package cn.acheng1314.pay.utils;

public class WXPayConstants {

	public enum SignType {
        MD5, HMACSHA256
    }

    public static final String DEFAULT_CHARSET  = "UTF-8";
    public static final String DOMAIN_API = "api.mch.weixin.qq.com";
    public static final String DOMAIN_API2 = "api2.mch.weixin.qq.com";
    public static final String DOMAIN_APIHK = "apihk.mch.weixin.qq.com";
    public static final String DOMAIN_APIUS = "apius.mch.weixin.qq.com";
    public static final String HTTPS_DOMAIN_API = "https://api.mch.weixin.qq.com";

    public static final String FAIL     = "FAIL";
    public static final String SUCCESS  = "SUCCESS";
    public static final String PAYERROR  = "PAYERROR";
    public static final String REFUND  = "NOTPAY"; // 转入退款
    public static final String NOTPAY  = "NOTPAY"; // 未支付
    public static final String CLOSED  = "CLOSED"; // 已关闭
    public static final String USERPAYING  = "USERPAYING"; // 用户支付中 
    public static final String HMACSHA256 = "HMAC-SHA256";
    public static final String MD5 = "MD5";

    public static final String FIELD_SIGN = "sign";
    public static final String FIELD_SIGN_TYPE = "sign_type";

    public static final String MICROPAY_URL_SUFFIX     = "/pay/micropay";
    public static final String UNIFIEDORDER_URL_SUFFIX = "/pay/unifiedorder";
    public static final String ORDERQUERY_URL_SUFFIX   = "/pay/orderquery";
    public static final String REVERSE_URL_SUFFIX      = "/secapi/pay/reverse";
    public static final String CLOSEORDER_URL_SUFFIX   = "/pay/closeorder";
    public static final String REFUND_URL_SUFFIX       = "/secapi/pay/refund";
    public static final String REFUNDQUERY_URL_SUFFIX  = "/pay/refundquery";
    public static final String DOWNLOADBILL_URL_SUFFIX = "/pay/downloadbill";
    public static final String REPORT_URL_SUFFIX       = "/payitil/report";
    public static final String SHORTURL_URL_SUFFIX     = "/tools/shorturl";
    public static final String AUTHCODETOOPENID_URL_SUFFIX = "/tools/authcodetoopenid";
    public static final String JSCODE2SESSION_URL = "https://api.weixin.qq.com/sns/jscode2session"; // 换取openid

    // sandbox
    public static final String SANDBOX_MICROPAY_URL_SUFFIX     = "/sandboxnew/pay/micropay";
    public static final String SANDBOX_UNIFIEDORDER_URL_SUFFIX = "/sandboxnew/pay/unifiedorder";
    public static final String SANDBOX_ORDERQUERY_URL_SUFFIX   = "/sandboxnew/pay/orderquery";
    public static final String SANDBOX_REVERSE_URL_SUFFIX      = "/sandboxnew/secapi/pay/reverse";
    public static final String SANDBOX_CLOSEORDER_URL_SUFFIX   = "/sandboxnew/pay/closeorder";
    public static final String SANDBOX_REFUND_URL_SUFFIX       = "/sandboxnew/secapi/pay/refund";
    public static final String SANDBOX_REFUNDQUERY_URL_SUFFIX  = "/sandboxnew/pay/refundquery";
    public static final String SANDBOX_DOWNLOADBILL_URL_SUFFIX = "/sandboxnew/pay/downloadbill";
    public static final String SANDBOX_REPORT_URL_SUFFIX       = "/sandboxnew/payitil/report";
    public static final String SANDBOX_SHORTURL_URL_SUFFIX     = "/sandboxnew/tools/shorturl";
    public static final String SANDBOX_AUTHCODETOOPENID_URL_SUFFIX = "/sandboxnew/tools/authcodetoopenid";
    
    
    public static final String ERROR_CODE="err_code";

    public static final String ERROR_CODE_DESC = "err_code_des";
    
    public static final String WEIXIN_PAY_APP_ID="WEIXIN_PAY_APP_ID";
    
    public static final String WEIXIN_PAY_MCHID="WEIXIN_PAY_MCHID"; //微信支付商户ID
    
    
    public static final String WEIXIN_PAY_DOMAIN_API="WEIXIN_PAY_DOMAIN_API";
    
    public static final String WEIXIN_PAY_UNIFIEDORDER_URL_SUFFIX = "WEIXIN_PAY_UNIFIEDORDER_URL_SUFFIX";
    
    
    public static final String WEIXIN_PAY_MICROPAY_URL_SUFFIX = "WEIXIN_PAY_MICROPAY_URL_SUFFIX";
    
    
    public static final String WEIXIN_PAY_ORDERQUERY_URL_SUFFIX="WEIXIN_PAY_ORDERQUERY_URL_SUFFIX";
    
    public static final String WEIXIN_PAY_REVERSE_URL_SUFFIX="WEIXIN_PAY_REVERSE_URL_SUFFIX";
    
    public static final String WEIXIN_PAY_KEY="WEIXIN_PAY_KEY";
    
    public static final String FEE_TYPE="CNY";
    
    public static final String WEIXIN_PAY_REPEAT_TIMES = "WEIXIN_PAY_REPEAT_TIMES";
    
    // 微信统一下单trade_type
    public static final String WX_TRADE_TYPE_JSAPI = "JSAPI"; // 小程序/公众号支付
    public static final String WX_TRADE_TYPE_NATIVE = "NATIVE"; // 原生扫码支付
    public static final String WX_TRADE_TYPE_APP = "APP"; // app支付
    public static final String WX_TRADE_TYPE_H5="MWEB"; //h5支付
}
