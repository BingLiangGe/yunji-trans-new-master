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
public class AsyncTaskUpdateFileNameDTO implements Serializable {

    /**
     * 转写任务编号/或者转写文本id
     */
    @NotBlank(message = "id不能为空")
    private String id;

    /**
     * 类型，指定id对应的表，voice| xml
     */
    @NotBlank(message = "type必须为voice 或者 xml其中一种")
    private String type;


    @NotBlank(message = "fileName不能为空")
    private String fileName;

}
