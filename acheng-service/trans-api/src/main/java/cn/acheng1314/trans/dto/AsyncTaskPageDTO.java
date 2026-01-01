package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/6 17:03
 */
@Data
public class AsyncTaskPageDTO implements Serializable {

    /**
     * 设备编号
     */
    @NotBlank(message = "deviceTag不能为空")
    private String deviceTag;

    @NotNull(message = "页数不能为空")
    private Integer pageSize;

    @NotNull(message = "页码不能为空")
    private Integer pageNum;

}
