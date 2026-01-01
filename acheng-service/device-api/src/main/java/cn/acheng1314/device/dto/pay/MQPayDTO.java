package cn.acheng1314.device.dto.pay;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class MQPayDTO {

    // 订单号
    public String orderId;
    //订单状态，1= 支付中，2=支付完成，3=支付失败，4=订单失效，5=其他
    public String orderStatus;
    // 订单二维码，当订单失效需要重新获取收款的url连接，订单号不变
    public String orderQrCode;

}
