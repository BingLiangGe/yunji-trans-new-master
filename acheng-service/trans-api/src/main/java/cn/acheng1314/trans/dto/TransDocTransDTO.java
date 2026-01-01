package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class TransDocTransDTO {

    @NotBlank(message = "文件地址不能为空")
    private String fileUrl;

    private String fileName;

    @NotNull(message = "文件大小不能为空")
    private BigDecimal fileSize;

    @NotBlank(message = "设备号不能为空")
    private String deviceTag;

    @NotNull(message = "源语言不能为空")
    private Integer fromId;

    @NotNull(message = "目标语言不能为空")
    private Integer toId;

    @NotBlank(message = "文件类型不能为空")
    private String fileType;

    private String status;

    //页码数
    private Integer docNum;

    //扩展字段
    private String ext;
}
