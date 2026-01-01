package cn.acheng1314.device.vo;

import cn.acheng1314.device.entity.DeviceWangYouConfig;
import lombok.Data;

@Data
public class DeviceWangYouConfigVO {

    //记录时间
    private Long time;

    //网优config
    private DeviceWangYouConfig config;

}
