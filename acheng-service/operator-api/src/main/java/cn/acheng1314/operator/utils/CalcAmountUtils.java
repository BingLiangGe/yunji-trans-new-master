package cn.acheng1314.operator.utils;

import acheng1314.cn.exceptions.ForbiddenException;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import lombok.SneakyThrows;

import java.math.BigDecimal;

/**
 * 计算金额工具类
 */
public class CalcAmountUtils {

    /**
     * 计算真实金额
     *
     * @param discountTypeEnum 折扣类型
     * @param originalPrice    真实金额
     * @param discountDetail   折扣
     * @return
     */
    @SneakyThrows
    public static BigDecimal calcActualPrice(DiscountTypeEnum discountTypeEnum, BigDecimal originalPrice, BigDecimal discountDetail) {
        switch (discountTypeEnum) {
            //折扣
            case DISCOUNT:
                discountDetail = discountDetail.divide(BigDecimal.TEN);
                return originalPrice.multiply(discountDetail).setScale(2, BigDecimal.ROUND_HALF_UP);
            //减免
            case REDUCE:
                return originalPrice.subtract(discountDetail);
            //无
            case NONE:
                return originalPrice;
            default:
                throw new ForbiddenException();
        }
    }

}
