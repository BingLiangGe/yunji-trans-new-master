package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class QaDeviceTypePageDTO implements Serializable {

    @NotNull(message = "pageNum不能为空")
    private Long pageNum;

    @NotNull(message = "pageSize不能为空")
    private Long pageSize;

    /**
     * 设备类型名称
     */
    private String deviceTypeName;
}
