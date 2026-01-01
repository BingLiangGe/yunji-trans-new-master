package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/3 13:52
 */
@Data
public class OrderRecordPageDTO implements Serializable {

    @NotBlank(message = "设备号不能为空")
    private String deviceTag;

    @NotNull(message = "页码不能为空")
    private Integer pageNum;

    @NotNull(message = "页大小不能为空")
    private Integer pageSize;

}
