package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class PayInfoCancelDTO {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    private String orderNo;
    private String deviceTag;   //设备唯一标识
    private String deviceTypeId;  //设备类型
    private String regionId;     //渠道Id
    private String startDate;   //开始时间
    private String endDate;     //结束时间
    private String payChannel;        //充值类型


}
