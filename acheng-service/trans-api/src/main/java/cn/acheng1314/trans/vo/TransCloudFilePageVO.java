package cn.acheng1314.trans.vo;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;

/**
 * 只存储音频文件
 *
 * @Title: 云盘文件DTO
 * @Author: X-TAN
 * @Date: 2020/6/6 17:03
 */
@Data
public class TransCloudFilePageVO implements Serializable {

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 当前文件大小
     */
    private String fileSize;


    /**
     * 相关文件（个）
     */
    private Integer fileNum;

    /**
     * 语言id
     */
    private Integer languageId;

    /**
     * 转写成功的转写编号
     */
    private String taskNo;

    /**
     * 状态 是否转写成功
     */
    private Boolean status;
}
