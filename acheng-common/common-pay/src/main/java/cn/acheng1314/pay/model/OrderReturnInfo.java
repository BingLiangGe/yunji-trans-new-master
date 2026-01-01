package cn.acheng1314.pay.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 下单返回结果
 */
@Data
public class OrderReturnInfo implements Serializable {
    /**
     * 返回状态码 SUCCESS/FAIL
     */
    private String return_code;
    /**
     * 返回信息
     */
    private String return_msg;
    /**
     * 业务结果	 SUCCESS/FAIL
     */
    private String result_code;
    /**
     * 公众账号ID
     */
    private String appid;
    /**
     * 商户号
     */
    private String mch_id;
    /**
     * 设备号
     */
    private String device_info;
    /**
     * 错误代码
     */
    private String err_code;
    /**
     * 错误代码描述
     */
    private String err_code_des;
    /**
     * 随机字符串
     */
    private String nonce_str;
    /**
     * 签名
     */
    private String sign;
    /**
     * 预支付交易会话标识
     */
    private String prepay_id;
    /**
     * 交易类型
     */
    private String trade_type;
    /**
     * 二维码链接
     */
    private String code_url;

}
