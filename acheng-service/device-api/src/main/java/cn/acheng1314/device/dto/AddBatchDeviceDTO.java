package cn.acheng1314.device.dto;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: JiaWen_Fang
 * @Description:
 * @Date: 2020/4/17 17:29
 * @Modified By:
 */
@Data
public class AddBatchDeviceDTO implements Serializable {

    @ApiModelProperty(required = true, value = "设备标签，唯一识别符", example = "AA99001")
    @NotNull(message = "设备批号不能为空！")
    private String lotCode;

    //    @NotBlank(message = "签名code不能为空")
    private String signCode;

    /**
     * 设备型号id
     */
    @ApiModelProperty(required = true, value = "设备类型ID", example = "99")
    @NotNull(message = "设备类型不能为空！")
    private Integer deviceTypeId;

    /**
     * 设备销售渠道ID
     */
    @ApiModelProperty(required = true, value = "区域ID", example = "99")
    @NotNull(message = "区域信息不能为空！")
    private Integer regionId;

    /**
     * 设备标识
     */
    @ApiModelProperty(required = true, value = "设备标识列表", example = "")
    @NotNull(message = "设备标识不能为空！")
    private List<AddDeviceExeclDTO> tagList;

    /**
     * 备注信息
     */
    @NotEmpty(message = "备注信息不能为空！")
    private String remark;
}
