package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DeviceCouponRelModel implements Serializable {

    @NotEmpty(message = "设备编号不能为空！")
    private String deviceTag;

    @NotNull(message = "优惠劵id不能为空！")
    private Long couponId;

    @NotEmpty(message = "优惠劵类型不能为空！")
    private String couponType;

    @NotNull(message = "开始时间不能为空！")
    private LocalDateTime beginTime;

    @NotNull(message = "结束时间不能为空！")
    private LocalDateTime endTime;

}
