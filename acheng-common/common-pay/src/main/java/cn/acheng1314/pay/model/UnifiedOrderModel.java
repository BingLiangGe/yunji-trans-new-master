package cn.acheng1314.pay.model;

import cn.acheng1314.pay.enums.TradeTypeEnum;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

@Builder
@AllArgsConstructor(access = AccessLevel.PRIVATE)
@Getter
public class UnifiedOrderModel extends BaseModel {
    /**
     * 公众账号ID 必填
     */
    private String appid;
    /**
     * 商户号 必填
     */
    private String mch_id;
    private String sub_appid;
    private String sub_mch_id;
    /**
     * 设备号
     */
    private String device_info;
    /**
     * 随机字符串 必填
     */
    private String nonce_str;
    /**
     * 签名 必填
     */
    private String sign;
    /**
     * 必填
     * 签名类型  默认为MD5，支持HMAC-SHA256和MD5。
     */
    private String sign_type;
    /**
     * 商品描述
     */
    private String body;
    /**
     * 商品详情 必填
     */
    private String detail;
    /**
     * 附加数据
     */
    private String attach;
    /**
     * 商户订单号 必填
     */
    private String out_trade_no;
    /**
     * 标价币种
     */
    private String fee_type;
    /**
     * 标价金额，单位为分 必填
     */
    private String total_fee;
    /**
     * 终端IP 必填
     */
    private String spbill_create_ip;
    /**
     * 交易起始时间
     */
    private String time_start;
    /**
     * 交易结束时间
     */
    private String time_expire;
    /**
     * 订单优惠标记
     */
    private String goods_tag;
    /**
     * 通知地址 必填
     */
    private String notify_url;
    /**
     * 交易类型 必填
     * JSAPI -JSAPI支付
     * NATIVE -Native支付
     * APP -APP支付
     *
     * @see TradeTypeEnum
     */
    private String trade_type;
    /**
     * 商品ID
     */
    private String product_id;
    /**
     * 指定支付方式
     */
    private String limit_pay;
    /**
     * 用户标识
     */
    private String openid;
    /**
     *
     */
    private String sub_openid;
    /**
     * 电子发票入口开放标识
     */
    private String receipt;
    /**
     * 电子发票入口开放标识
     */
    private String scene_info;
    /**
     *
     */
    private String profit_sharing;
}
