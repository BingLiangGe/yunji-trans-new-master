package cn.acheng1314.device.dto;

import lombok.Data;

@Data
public class DevicePushMsgPageDTO {

    private Long pageSize;

    private Long pageNum;

    private String userId;
}
