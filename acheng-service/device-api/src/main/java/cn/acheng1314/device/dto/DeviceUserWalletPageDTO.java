package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DeviceUserWalletPageDTO {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    private String tag; //设备唯一标识
    private Integer regionId; //渠道id
    private String mobile; //用户账户

    private Integer deviceTypeId; //设备类型id
    private String lotCode; //设备批号

    private Integer vipId; //会员id
    private String startActivityTime; //激活时间 开始时间
    private String endActivityTime; //激活时间 结束时间
    private String vipStartTime; //会员有效期筛选 开始时间
    private String vipEndTime; //会员有效期筛选 结束时间



}
