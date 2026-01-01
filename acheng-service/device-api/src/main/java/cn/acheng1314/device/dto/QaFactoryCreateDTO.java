package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class QaFactoryCreateDTO implements Serializable {

    /**
     * 工厂名称
     */
    @NotBlank(message = "工厂名称不能为空")
    private String factoryName;

    /**
     * 工厂地址
     */
    @NotBlank(message = "工厂地址不能为空")
    private String factoryAddress;

}
