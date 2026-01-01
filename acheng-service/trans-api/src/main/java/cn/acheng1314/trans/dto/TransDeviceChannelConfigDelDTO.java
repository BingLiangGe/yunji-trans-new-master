package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class TransDeviceChannelConfigDelDTO implements Serializable {

    @NotBlank(message = "设别编号不能为空")
    private String deviceTag;

    @NotNull(message = "通道编号不能为空")
    private Integer channelId;

}
