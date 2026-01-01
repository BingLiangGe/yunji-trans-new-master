package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel
public class AppVersionDTO implements Serializable {

    /**
     * app包名
     */
    private String packageName;

    /**
     * app版本
     */
    private Integer version;

}
