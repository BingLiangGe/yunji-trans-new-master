package cn.acheng1314.device.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 活动信息
 */
@Data
public class ServiceDocVO implements Serializable {

    private Long id;
    private String serveName;
    private String docName;
    private String docUrl;
    private String remark;
    private Integer state;
}
