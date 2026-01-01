package cn.acheng1314.device.dto;

import lombok.Data;

@Data
public class DeviceCloudFilePageDTO {

    private Long pageSize;

    private Long pageNum;

    private String deviceTag;

    private String businessType;

    private String type;

    //文档归类 DOC:文档 音频:VOICE 图片:IMG 其他:OTHER
    private String classify;

    private String userId;

    private String nickName;

    private Integer regionId;
}
