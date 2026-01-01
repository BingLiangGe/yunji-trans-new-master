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
public class CreateAsyncTranslateTaskDTO implements Serializable {
    /**
     * 源文本文件id
     */
    @NotNull(message = "源文本文件id不能为空")
    private String id;
    /**
     * 目标语言id
     */
    @NotNull(message = "targetLanguageId不能为空")
    private Integer targetLanguageId;

    /**
     * 转写后的文件名
     */
    @NotBlank(message = "文件名不能为空")
    private String fileName;
}
