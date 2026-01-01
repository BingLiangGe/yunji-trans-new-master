package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

@Data
public class DeviceSdkVersionUpdateDTO implements Serializable {

    /**
     * 版本号
     */
    @NotNull(message = "id不能为空！")
    private Integer id;
}
