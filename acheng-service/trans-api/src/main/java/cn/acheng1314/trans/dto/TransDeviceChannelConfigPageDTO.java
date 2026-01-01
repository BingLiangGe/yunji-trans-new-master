package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class TransDeviceChannelConfigPageDTO implements Serializable {

    /**
     * 设备编号
     */
    private String deviceTag;

    private Integer channelId;

    @NotNull(message = "pageNum不能为空")
    private Integer pageNum;

    @NotNull(message = "pageSize不能为空")
    private Integer pageSize;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

}
