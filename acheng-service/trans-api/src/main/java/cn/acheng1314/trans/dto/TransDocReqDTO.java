package cn.acheng1314.trans.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TransDocReqDTO {

    @NotBlank(message = "文件地址不能为空")
    private String fileUrl;

    @NotBlank(message = "文件名称")
    private String fileName;

    /**
     * 源语言id
     */
    @ApiModelProperty(required = true, value = "源语言ID", example = "26")
    @NotNull(message = "源语言ID不能为空")
    private Integer fromId;

    /**
     * 译文语言id
     */
    @ApiModelProperty(required = true, value = "目标语言ID", example = "122")
    @NotNull(message = "目标语言ID不能为空")
    private Integer toId;

    /**
     * 调用的设备号
     */
    @ApiModelProperty(required = true, value = "设备id", example = "12345213")
    @NotNull(message = "设备号不能为空")
    private String deviceTag;

    /**
     * 文件大小（kb）
     */
    @NotNull(message = "文件大小不能为空")
    private BigDecimal fileSize;

    @NotBlank(message = "文件类型")
    private String fileType;

//            2：翻译后的pdf文件，支持格式：word、pdf、img。
//            3：翻译后的word文件（支持格式：word、pdf)；ppt文件（支持格式：img、ppt）；excel文件（支持格式：excel）
//    @NotNull(message = "翻译后文件格式不能为空")
//    private Integer toFileType;

    @NotBlank(message = "文件夹不能为空")
    private String folder;

    @NotBlank(message = "文件名不能为空")
    private String fileKey;

    //扩展字段
    private String ext;

}
