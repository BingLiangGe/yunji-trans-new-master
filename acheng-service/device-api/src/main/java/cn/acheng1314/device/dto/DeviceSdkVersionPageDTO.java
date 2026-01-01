package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class DeviceSdkVersionPageDTO implements Serializable {

    /**
     * 版本号
     */
    @NotNull(message = "pageNum不能为空！")
    private Integer pageNum;

    /**
     * 秘钥组
     */
    @NotNull(message = "pageSize不能为空！")
    private Integer pageSize;

}
