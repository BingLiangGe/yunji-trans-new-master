package cn.acheng1314.device.dto;

import org.springframework.stereotype.Component;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Component
@Data
public class DeviceMatchDTO {

	@NotBlank(message = "设备id不能为空")
	private String deviceId;
	@NotBlank(message = "配对码不能为空")
	private String code;
	@NotBlank(message = "目标配对码不能为空")
	private String matchCode;
	@NotBlank(message = "目标设备id不能为空")
	private String matchDeviceId;

}
