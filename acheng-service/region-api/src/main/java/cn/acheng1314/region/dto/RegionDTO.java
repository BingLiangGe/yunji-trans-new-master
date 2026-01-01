package cn.acheng1314.region.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel(value = "创建、修改渠道对象")
public class RegionDTO implements Serializable {

    @ApiModelProperty(required = true, value = "渠道ID，修改才存在！", example = "999")
    private Integer id;

    @ApiModelProperty(required = true, value = "渠道名称", example = "渠道001")
    @NotEmpty(message = "渠道名称不能为空！")
    private String name;

    @ApiModelProperty(required = true, value = "服务商Id", example = "1")
    @NotNull(message = "服务商Id不能为空！")
    private Integer serviceProviderId;

    @ApiModelProperty(required = true, value = "渠道详细描述", example = "渠道001是中国境内最大的渠道之一")
    @NotEmpty(message = "渠道详细描述不能缺少！")
    private String remark;

    @ApiModelProperty(required = true, value = "公司集团", example = "渠道001是中国境内最大的渠道之一")
    @NotNull(message = "是否是公司集团！")
    private Boolean isCompany;

    /**
     * 翻译通道id列表
     */
    @NotNull(message = "channelIds不能为空")
    private List<Integer> channelIds;
}
