package cn.acheng1314.operator.dto;

import cn.acheng1314.operator.entity.CloudManagerBanner;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class CloudManagerBannerAddDTO {

    @NotBlank(message = "图片不能为空")
    private String imgUrl;

    @NotNull(message = "渠道不能为空")
    private Integer regionId;

    @NotNull(message = "设备类型不能为空")
    private Integer deviceTypeId;

    @NotBlank(message = "操作标记不能为空")
    private String action;

    private String ext;

    private String apiUrl;

    private Integer sort;

    public CloudManagerBanner getCloudManagerBanner() {
        CloudManagerBanner cloudManagerBanner = new CloudManagerBanner();
        cloudManagerBanner.setImgUrl(this.imgUrl);
        cloudManagerBanner.setDeviceTypeId(this.deviceTypeId);
        cloudManagerBanner.setRegionId(this.regionId);
        cloudManagerBanner.setApiUrl(this.apiUrl);
        cloudManagerBanner.setSort(this.sort);
        cloudManagerBanner.setExt(this.ext);
        cloudManagerBanner.setAction(this.action);
        return cloudManagerBanner;
    }
}
