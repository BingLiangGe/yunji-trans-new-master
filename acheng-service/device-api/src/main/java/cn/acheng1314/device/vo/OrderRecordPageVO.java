package cn.acheng1314.device.vo;

import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.entity.PayInfo;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title: 订单记录分页查询返回结果
 * @Author: X-TAN
 * @Date: 2020/7/3 14:04
 */
@Data
public class OrderRecordPageVO implements Serializable {

    /**
     * 设备编号
     */
    private String deviceTag;

    /**
     * 购买的语音时长（分）/ 网盘空间到期时间（月）
     */
    private Integer time;

    /**
     * 套餐金额
     */
    private BigDecimal amount;

    /**
     * 折扣优惠金额
     */
    private BigDecimal discountAmount;

    /**
     * 实际支付金额
     */
    private BigDecimal actualAmount;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 支付完成时间
     */
    private LocalDateTime payTime;

    /**
     * 到期时间
     */
    private LocalDateTime dueDateTime;

    /**
     * 是否支付成功
     */
    private Boolean isPay = Boolean.FALSE;


    /**
     * 封装返回参数
     *
     * @param item
     * @param timeLength
     * @return
     */
    public static OrderRecordPageVO builder(PayInfo item, Integer timeLength) {
        OrderRecordPageVO order = new OrderRecordPageVO();
        order.setTime(timeLength);
        order.setAmount(item.getOriginalAmt());
        order.setActualAmount(item.getPayAmt());
        order.setDiscountAmount(item.getOriginalAmt().subtract(item.getPayAmt()).setScale(2, BigDecimal.ROUND_HALF_UP));
        order.setDeviceTag(item.getDeviceTag());
        order.setCreateTime(item.getCreateTime());
        if (PayStatusEnum.PAY_SUCCESS.getCode().equals(item.getPayStatus())) {
            order.setIsPay(Boolean.TRUE);
            order.setPayTime(item.getPayTime());
            order.setDueDateTime(item.getPayTime().plusMonths(timeLength));
        }
        return order;
    }
}
