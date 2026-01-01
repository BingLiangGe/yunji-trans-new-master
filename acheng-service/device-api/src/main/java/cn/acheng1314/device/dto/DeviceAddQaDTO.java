package cn.acheng1314.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;


@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class DeviceAddQaDTO {

    /**
     * ic(设备号)
     */
    @NotBlank(message = "ic不能为空")
    private String ic;

    /**
     * 设备类型code
     */
    @NotBlank(message = "设备类型不能为空")
    private String deviceTypeCode;
}
