package cn.acheng1314.device.dto;

import cn.acheng1314.device.entity.CloudManagerComponent;
import lombok.Data;

@Data
public class CloudManagerComponentAddDTO {

    private String title;

    private String imgUrl;

    private String apiUrl;

    private Integer regionId;

    private Integer deviceTypeId;

    //组件类型 0:设备能力 1:设备服务
    private Integer type;

    private Integer sort;

    //前端路由字段
    private String routTag;

    private String version;

    private String system;

    public CloudManagerComponent getCloudManagerComponent(){
        CloudManagerComponent cloudManagerComponent = new CloudManagerComponent();
        cloudManagerComponent.setTitle(this.title);
        cloudManagerComponent.setApiUrl(this.apiUrl);
        cloudManagerComponent.setImgUrl(this.imgUrl);
        cloudManagerComponent.setRegionId(this.regionId);
        cloudManagerComponent.setDeviceTypeId(this.deviceTypeId);
        cloudManagerComponent.setType(this.type);
        cloudManagerComponent.setSort(this.sort);
        cloudManagerComponent.setRoutTag(this.routTag);
//        cloudManagerComponent.setSystem(this.system);
//        cloudManagerComponent.setVersion(this.version);
        return cloudManagerComponent;
    }

}
