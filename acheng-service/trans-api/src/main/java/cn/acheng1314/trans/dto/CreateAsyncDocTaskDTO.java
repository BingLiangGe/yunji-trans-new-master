package cn.acheng1314.trans.dto;

import com.baomidou.mybatisplus.annotation.TableField;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class CreateAsyncDocTaskDTO implements Serializable {

    /**
     * 设备编号
     */
    @NotBlank(message = "设备编号不能为空")
    String deviceTag;

    /**
     * 语言id
     */
    @NotNull(message = "源语言id不能为空")
    Integer sourceLanguageId;

    /**
     * 语言id
     */
    @NotNull(message = "目标语言id不能为空")
    Integer targetLanguageId;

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
     * 文件大小 （kb）
     */
    @NotNull(message = "文件大小不能为空")
    private BigDecimal fileSize;

    /**
     * 文件位置 用于区分文件
     */
    @NotNull(message = "文件大小不能为空")
    private String filePath;
}
