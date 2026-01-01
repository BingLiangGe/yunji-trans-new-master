package cn.acheng1314.device.dto.skydrive;

import cn.acheng1314.device.constant.SkydriveTypeEnum;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@ApiModel("添加网盘使用记录包装信息")
public class AddSkydriveUseDTO implements Serializable {
    /**
     * 设备唯一标识
     */
    @ApiModelProperty(required = true, value = "设备唯一标识", example = "AF0001")
    @NotNull(message = "设备唯一标识不能为空！")
    private String deviceTag;

    /**
     * 文件名
     */
    @ApiModelProperty(required = true, value = "文件名", example = "20201212123.png")
    @NotNull(message = "文件名不能为空！")
    private String fileName;

    /**
     * 文件类型
     */
    @TableField(value = "file_type")
    @ApiModelProperty(required = true, value = "文件名", example = "20201212123.png")
    @NotNull(message = "文件名不能为空！")
    private String fileType;

    /**
     * 文件大小（kb）
     */
    @ApiModelProperty(required = true, value = "文件大小", example = "2356")
    @NotNull(message = "文件名不能为空！")
    private BigDecimal fileSize;

    /**
     * 语言
     */
    @ApiModelProperty(required = true, value = "语言", example = "中文")
    @NotNull(message = "语言不能为空！")
    private String language;

    /**
     * 网盘类型
     *
     * @see SkydriveTypeEnum
     */
    @ApiModelProperty(required = true, value = "网盘类型", example = "LOCAL")
    @NotNull(message = "网盘类型不能为空！")
    private String skydriveType;
}
