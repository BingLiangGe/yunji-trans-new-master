package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * 批量添加设备优惠劵关联
 */
@Data
public class AddBatchCouponRelDTO implements Serializable {

    @NotNull(message = "优惠劵关联信息不能为空！")
    private List<DeviceCouponRelModel> modelList;

}
