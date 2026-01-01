package cn.acheng1314.region.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
public class RegionPageVO implements Serializable {
    @ApiModelProperty(required = true, value = "渠道唯一识别标志", example = "AA99001")
    private Integer id;

    @ApiModelProperty(required = true, value = "渠道名", example = "渠道")
    private String regionName;

    @ApiModelProperty(required = true, value = "服务商名", example = "JD")
    private String serviceProviderName;

    @ApiModelProperty(required = true, value = "渠道描述", example = "最好的渠道")
    private String remark;

    @ApiModelProperty(required = true, value = "是否为企业集团", example = "true")
    private Boolean isCompany;

    @ApiModelProperty(required = true, value = "翻译通道信息", example = "true")
    private List<TransChannelVO> channels;
}
