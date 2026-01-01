package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("添加app更新请求信息包装")
public class AddAppUpdateDTO implements Serializable {

    @NotNull(message = "app名称不能为空")
    private String appName;

    @NotNull(message = "app类型不能为空")
    private Integer appTypeId;

    @NotNull(message = "渠道信息不能为空")
    private Integer regionId;

    @NotNull(message = "是否为灰度更新不能为空")
    private Boolean isBeta;

    @NotNull(message = "app版本不能为空")
    private Integer appVersion;

    @NotNull(message = "app下载地址不能为空")
    private String url;

    @NotNull(message = "设备类型不存在")
    private Integer deviceType;

    private String appVersionName;

    private String remark;

    private List<String> tags;

    /**
     * 是否为强制更新
     */
    @NotNull(message = "是否为强制更新信息不能为空")
    private Boolean updateTag;
    /**
     * 是否为企业
     */
    @NotNull(message = "企业版本信息不能为空")
    private Boolean isCompany;

}
