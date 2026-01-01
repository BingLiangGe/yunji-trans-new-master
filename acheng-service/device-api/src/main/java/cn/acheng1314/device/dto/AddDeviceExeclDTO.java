package cn.acheng1314.device.dto;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Author: JiaWen_Fang
 * @Description: 设备入库标识
 * @Date: 2020/4/16 19:06
 * @Modified By:
 */
@Data
public class AddDeviceExeclDTO implements Serializable {

    /**
     * 设备识别号
     */
    @Excel(name = "设备识别号", orderNum = "0")
    @NotNull
    private String tag;
}
