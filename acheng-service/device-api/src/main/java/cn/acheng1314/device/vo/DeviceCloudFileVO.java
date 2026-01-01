package cn.acheng1314.device.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

@Data
public class DeviceCloudFileVO {
    private String nickName;
    private String voiceUrl;
    private List<ShareTextVO> text;
    private String asyncType;
    private Integer sourceId;
    private String sourceName;
    private String sourceImg;
    private String sourceCode;
    private Integer targetId;
    private String targetName;
    private String targetImg;
    private String targetCode;
    private String size;
    private BigDecimal time;
    private String fileId;
    private String businessType;
}
