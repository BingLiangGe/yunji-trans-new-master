package cn.acheng1314.device.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeviceCloudFolderDTO {

    private String deviceTag;

    private String userId;

    private String fileId;

    private String businessType;

    private BigDecimal size;

    private String fileType;

//    private String fileCode;

    private String nickName;

    private String fileName;

    private String resource;

    private String folderId;

    //文档归类
    private String classify;

    private String asyncFileType;

    private LocalDateTime createTime;
}
