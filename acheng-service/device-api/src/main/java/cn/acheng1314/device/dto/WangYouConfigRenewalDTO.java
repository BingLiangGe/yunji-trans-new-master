package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

@Data
public class WangYouConfigRenewalDTO {

    @NotNull(message = "imei不能为空")
    private List<String> imeis;
}
