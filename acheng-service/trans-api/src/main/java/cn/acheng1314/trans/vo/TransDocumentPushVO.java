package cn.acheng1314.trans.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransDocumentPushVO {

    private String fileName;

    private BigDecimal fileSize;

    private Integer langId;

    private String fileUrl;

    private String ext;
}
