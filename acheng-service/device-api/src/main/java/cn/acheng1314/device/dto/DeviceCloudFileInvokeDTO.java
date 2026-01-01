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
public class DeviceCloudFileInvokeDTO {

    private String userId;

    private String deviceTag;

    private String name;

    private String nickName;

    private String text;

    private String voiceUrl;

    private String textUrl;

    private String businessType;

    /**
     * 音频时长（秒）
     */
    private BigDecimal time;

    /**
     * 文件大小（kb）
     */
    private BigDecimal size;

    private Integer fromId;

    private Integer toId;

    private String folderId;

    private String asyncFileKey;

    private String asyncFolder;

    private String asyncType;

    private String fileType;

    private String taskNo;

    private String classify;

    /**
     * 来源
     */
    private String resource;

    private LocalDateTime createTime;
}
