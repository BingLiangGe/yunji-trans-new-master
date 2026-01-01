package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class DeviceSdkVersionAddDTO implements Serializable {

    /**
     * 渠道id
     */
    @NotNull(message = "渠道id不能为空！")
    private Integer regionId;

    /**
     * 版本号
     */
    @NotBlank(message = "版本号不能为空！")
    private String version;
}
