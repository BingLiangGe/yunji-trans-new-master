package cn.acheng1314.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

/**
 * 根据设备编号获取设备信息
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetDeviceByTagDTO implements Serializable {

    @NotBlank(message = "设备编号必须存在！")
    private String deviceTag;
}
