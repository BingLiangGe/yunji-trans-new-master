package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;
import java.util.List;

@Data
public class TransDeviceChannelConfigAddBatchDTO implements Serializable {

    @NotEmpty(message = "configs不能为空")
    private List<TransDeviceChannelConfigAddDTO> configs;

}
