package cn.acheng1314.region.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/**
 * @author fangjiawen
 * @date 2020/4/13 10:52
 * @Description:
 */
@Data
@ApiModel("国家服务商询返回信息")
public class CountryProviderPageVO {

    @ApiModelProperty(required = true, value = "主键id", example = "1")
    private Long id;

    @ApiModelProperty(required = true, value = "服务商id", example = "1")
    private Integer providerId;

    @ApiModelProperty(required = true, value = "服务商名称", example = "JD001")
    private String providerName;

    @ApiModelProperty(required = true, value = "服务商Url", example = "http://192.168.0.200:4999")
    private String providerUrl;

    @ApiModelProperty(required = true, value = "服务商WS", example = "ws://192.168.0.200:4999")
    private String providerWs;

    @ApiModelProperty(required = true, value = "服务商oss", example = "http://oss.aliyun")
    private String providerOss;

    @ApiModelProperty(required = true, value = "服务商描述", example = "服务商001是中国境内最大的服务商之一")
    private String providerRemark;

    @ApiModelProperty(required = true, value = "国家id", example = "1")
    private Long countryId;

    @ApiModelProperty(required = true, value = "国家简称", example = "CN")
    private String countryShortName;

    @ApiModelProperty(required = true, value = "国家中文名", example = "中国")
    private String countryChineseName;


}
