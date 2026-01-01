package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 *
 * @Title: 云盘文件DTO
 * @Author: X-TAN
 * @Date: 2020/6/6 17:03
 */
@Data
public class TransCloudFileDTO implements Serializable {
    /**
     * 设备编号
     */
    @NotBlank(message = "设备编号不能为空")
    private String deviceTag;

    /**
     * 异步转写编号，是否有发起转写
     */
    private String taskNo;

    /**
     * 语言id
     */
    @NotNull(message = "语言id不能为空")
    Integer languageId;

    /**
     * 用于展示给用户的文件名称
     */
    @NotBlank(message = "文件名称不能为空")
    String fileName;


    @NotBlank(message = "云文件key不能为空")
    private String key;


    @NotBlank(message = "云文件夹不能为空")
    private String folder;

    /**
     * 文件类型
     *
     * @see cn.acheng1314.trans.enums.CloudFileTypeEnum
     */
    @NotBlank(message = "文件类型不能为空")
    private String fileType;

    /**
     * 文件类型
     *
     * @see cn.acheng1314.trans.enums.CloudFileBusinessTypeEnum
     */
    @NotBlank(message = "业务类型不能为空")
    private String businessType;

    @NotBlank(message = "设备类型不能为空")
    private String deviceType;

    /**
     * 语音时长 (s)
     */
    private BigDecimal time;

    /**
     * 文件大小 （kb）
     */
    @NotNull(message = "文件大小不能为空")
    private BigDecimal fileSize;

    /**
     * 文件来源
     */
    private String resource;
}
