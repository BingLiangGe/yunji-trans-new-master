package cn.acheng1314.operator.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class CouponIdsAndTypeDTO implements Serializable {
    /**
     * 优惠劵ids
     */
    @NotNull(message = "优惠劵ids不能为空！")
    private List<Long> couponIds;

    @NotEmpty(message = "优惠劵类型不能为空！")
    private String couponType;

}
