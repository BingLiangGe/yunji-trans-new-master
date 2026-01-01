package cn.acheng1314.trans.vo;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class TransCloudFileVO {

    //文件id
    private String fileId;

    //文件名
    private String fileName;

    //文件大小 kb
    private BigDecimal fileSize;

    //语言id
    private Integer languageId;

    //语言名称
    private String languageName;

    //时长 秒
    private BigDecimal time;

    //文件地址
    private String ossUrl;

    //网盘类型 LOCAL：归属地网盘 INTER：国际网盘
    private String skyDriveType;

    //文件类型-VOICE：音频，JSON-json文本，TXT-文本，XML-xml文本
    private String fileType;

    //设备类型名
    private String deviceType;

    //业务类型 ASYNC_TRANSFER
    private String businessType;

    //扩展字段
    private String ext;

    //创建时间
    private LocalDateTime createTime;
}
