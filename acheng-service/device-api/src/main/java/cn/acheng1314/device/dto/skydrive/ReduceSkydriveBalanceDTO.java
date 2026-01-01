package cn.acheng1314.device.dto.skydrive;

import cn.acheng1314.device.constant.SkydriveTypeEnum;
import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("减少网盘记录包装类")
public class ReduceSkydriveBalanceDTO implements Serializable {

    /**
     * 渠道
     */
    @ApiModelProperty(required = true, value = "设备唯一标识", example = "AF00001")
    @NotNull(message = "设备唯一标识不能为空！")
    private String deviceTag;

    /**
     * 区域id
     */
    @ApiModelProperty(required = true, value = "区域id", example = "1")
    @NotNull(message = "区域id不能为空！")
    private Integer regionId;

    /**
     * 网盘类型
     *
     * @see cn.acheng1314.device.constant.SkydriveTypeEnum
     */
    @ApiModelProperty(required = true, value = "网盘类型", example = "LOCAL")
    @NotNull(message = "网盘类型不能为空！")
    private String type;

    /**
     * 文件名
     */
    @ApiModelProperty(required = true, value = "文件名", example = "20201212123.png")
    @NotNull(message = "文件名不能为空！")
    private String fileName;

    /**
     * 文件类型
     */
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
