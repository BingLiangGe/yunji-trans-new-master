package cn.acheng1314.trans.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransVipPriceVO {

    private Integer id;

    private Integer vipId;

    private Integer regionId;

    //设备类型集合 ","分割
    private String deviceTypeIds;

    //时长（月）
    private Integer time;

    //原价
    private BigDecimal actualAmt;

    //优惠金额
    private BigDecimal discountAmt;

    //支付金额
    private BigDecimal payAmt;

}
