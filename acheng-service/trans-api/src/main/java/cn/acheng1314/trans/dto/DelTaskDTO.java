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
public class DelTaskDTO implements Serializable {

    /**
     * 转写任务编号
     */
    @NotBlank(message = "id不能为空")
    private String id;

    /**
     * 是否删除网盘文件
     */
    private Boolean isDelCloud;
}
