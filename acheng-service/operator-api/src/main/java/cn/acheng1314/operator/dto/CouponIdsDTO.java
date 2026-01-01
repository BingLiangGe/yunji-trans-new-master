package cn.acheng1314.operator.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@AllArgsConstructor
public class CouponIdsDTO implements Serializable {
    /**
     * 优惠劵ids
     */
    @NotNull(message = "优惠劵ids不能为空！")
    private List<Long> couponIds;

    public CouponIdsDTO() {
    }
}
