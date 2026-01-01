package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class CloudManagerComponentQueryDTO {

    @NotBlank(message = "设备号不能为空")
    private String deviceTag;
}
