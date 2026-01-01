package cn.acheng1314.operator.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class PayCoinMealDTO {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    private Integer id;     //云币数量

    private BigDecimal coinNum;     //云币数量

    private BigDecimal originalPrice;  //原价（元）

    private BigDecimal actualPrice;  //实付金额

    private String discountType;  //折扣类型（DISCOUNT:折扣,REDUCE:减免

    private BigDecimal discountDetail;  //优惠金额

    private LocalDateTime startTime;  //开始时间

    private LocalDateTime endTime;  //结束时间

    private Integer times;  //享受次数

}
