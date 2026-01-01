package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class QaDeviceIcChangeDTO {

    /**
     * 新ic号
     */
    @NotBlank(message = "ic不能为空")
    private String ic;

    /**
     * ble设备号
     */
    @NotBlank(message = "ble不能为空")
    private String ble;

    /**
     * 操作人id
     */
    @NotNull(message = "操作人不能为空")
    private Long adminUserId;

    /**
     * 备注
     */
    @NotBlank(message = "备注不能为空")
    private String remark;

}
