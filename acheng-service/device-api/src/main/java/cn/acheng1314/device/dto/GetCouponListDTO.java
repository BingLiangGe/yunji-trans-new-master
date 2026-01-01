package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

/**
 * 获取优惠劵信息
 */
@Data
public class GetCouponListDTO implements Serializable {

    @NotEmpty(message = "设备编号不能为空！")
    private String deviceTag;

    private String resourcesType;


}
