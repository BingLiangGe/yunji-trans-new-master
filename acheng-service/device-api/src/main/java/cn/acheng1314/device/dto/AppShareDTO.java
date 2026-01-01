package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.io.Serializable;

@Data
public class AppShareDTO implements Serializable {

    /**
     * 用户id
     */
    private String userId;

    /**
     * 业务类型
     */
    @NotNull(message = "业务类型不能为空！")
    private String businessType;

    /**
     * 文件id
     */
    private String fileId;

//    /**
//     * 文件id
//     */
//    private String folderId;

    /**
     * 是否需要时间  false = 不需要 true = 需要
     */
    private Boolean isDate;
}
