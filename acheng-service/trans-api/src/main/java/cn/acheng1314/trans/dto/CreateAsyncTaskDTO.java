package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/6 17:03
 */
@Data
public class CreateAsyncTaskDTO implements Serializable {

    /**
     * 设备编号
     */
    @NotBlank(message = "设备编号不能为空")
    String deviceTag;

    /**
     * 语言id
     */
    @NotNull(message = "语言id不能为空")
    Integer languageId;

    /**
     * oss文件夹
     */
    @NotBlank(message = "文件夹不能为空")
    String folder;

    /**
     * oss文件key
     */
    @NotBlank(message = "文件名不能为空")
    String key;

    /**
     * 用于展示给用户的文件名称
     */
    @NotBlank(message = "文件名称不能为空")
    String fileName;

    /**
     * 文件格式
     */
    @NotBlank(message = "文件格式不能为空")
    String fileType;

    /**
     * 语音时长 (秒)
     */
    @NotNull(message = "语言时长不能为空")
    private BigDecimal time;


    /**
     * 文件大小 （kb）
     */
    @NotNull(message = "文件大小不能为空")
    private BigDecimal fileSize;

    private String taskNo;

    /**
     * 云文件id
     */
    private String fileId;

    /**
     * 来源
     */
    private String resource;
}
