package cn.acheng1314.device.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class DeviceCloudFolderVO {

    private String id;

    private String fileId;

    private String parentId;

    private String name;

    private String nickName;

    private String classify;

    private BigDecimal size;

    private String imgUrl;

    private String resource;

    private Integer type;

    private LocalDateTime createTime;

    private Integer fromId;

    private Integer toId;

    private String fileUrl;

    private String businessType;

    private String taskNo;
}
