package cn.acheng1314.operator.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CoinMealVO {

    private Integer id;

    private BigDecimal coinNum;

    private BigDecimal originalPrice;

    private BigDecimal actualPrice;

    //优惠金额
    private BigDecimal discountDetail;

    private String discountType;

    //是否拥有优惠 0：false 1：true
    private Boolean hasDiscount;

}
