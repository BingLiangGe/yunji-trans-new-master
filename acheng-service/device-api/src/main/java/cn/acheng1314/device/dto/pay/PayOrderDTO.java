package cn.acheng1314.device.dto.pay;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 设备支付请求包装类
 */
@Data
public class PayOrderDTO implements Serializable {

    /**
     * 支付渠道
     *
     * @see cn.acheng1314.pay.constant.PayChannelEnum
     */
    @NotNull(message = "支付方式不能为空")
    private String payChannel;

    /**
     * 资源类型
     * @see cn.acheng1314.operator.constant.DeviceResourcesEnum
     */
    @NotNull(message = "资源类型不能为空")
    private String resourceType;

    /**
     * 套餐id
     */
    @NotNull(message = "套餐信息不能为空")
    private Long mealId;

    /**
     * 设备编号
     */
    @NotNull(message = "设备唯一标识不能为空")
    private String deviceTag;

    /**
     * 使用优惠劵id
     */
    private List<Long> couponIdList;

    /**
     * 绑定账号
     */
    private String account;

    private String ip;

}
