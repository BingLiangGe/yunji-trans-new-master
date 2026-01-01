package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/3 15:10
 */
@Data
public class AsyncTaskUseRecordSubTaskPageDTO implements Serializable {

    @NotBlank(message = "转写编号不能为空")
    private String taskNo;

    @NotNull(message = "页码不能为空")
    private Integer pageNum;

    @NotNull(message = "页大小不能为空")
    private Integer pageSize;

}
