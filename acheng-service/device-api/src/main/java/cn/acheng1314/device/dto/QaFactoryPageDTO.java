package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class QaFactoryPageDTO implements Serializable {

    /**
     * 工厂名称
     */
    private String factoryName;

    @NotNull(message = "pageNum不能为空")
    private Long pageNum;

    @NotNull(message = "pageSize不能为空")
    private Long pageSize;

}
