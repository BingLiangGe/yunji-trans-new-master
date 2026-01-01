package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Data
public class QaDeviceAddDTO implements Serializable {

    /**
     * 工厂名称
     */
    @NotBlank(message = "工厂Id不能为空")
    private String factoryId;

    /**
     * 设备类型id不能为空
     */
    @NotBlank(message = "deviceTypeId不能为空")
    private String deviceTypeId;
    /**
     * 设备号excel
     */
    @NotEmpty(message = "设备号列表不能为空")
    private List<String> deviceTags;

    /**
     * 操作人
     */
    private String testOperator;

}
