package cn.acheng1314.trans.vo;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransDocDetailVO {

    private String orderNo;

    private String status;

    private String fileName;

    private String fileUrl;

    private BigDecimal fileSize;
}
