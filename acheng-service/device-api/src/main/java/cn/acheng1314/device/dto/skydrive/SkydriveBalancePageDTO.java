package cn.acheng1314.device.dto.skydrive;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("查询网盘余额包装")
public class SkydriveBalancePageDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！")
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！")
    private Long pageNum;

    @ApiModelProperty(required = false, value = "设备唯一标识", example = "AF0001")
    private String deviceTag;

    @ApiModelProperty(required = false, value = "区域id", example = "1")
    private Integer regionId;

    @ApiModelProperty(required = false, value = "绑定账号", example = "155245")
    private String account;

    @ApiModelProperty(required = true, value = "网盘类型", example = "LOCAL")
    @NotNull(message = "网盘类型不能为空！")
    private String type;

    /**
     * 是否即将过期
     */
    @ApiModelProperty(required = false, value = "是否即将过期", example = "true")
    private Boolean isExpiring;

    @ApiModelProperty(required = false, value = "开始时间", example = "2020-03-11 22:53:23")
    private LocalDateTime beginTime;

    @ApiModelProperty(required = false, value = "结束时间", example = "2020-03-11 22:53:23")
    private LocalDateTime endTime;


}
