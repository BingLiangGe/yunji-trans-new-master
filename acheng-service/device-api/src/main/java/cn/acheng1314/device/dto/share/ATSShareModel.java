package cn.acheng1314.device.dto.share;

import lombok.Data;

/**
 * 对话翻译分享model
 */
@Data
public class ATSShareModel {

    private Integer fromId;
    private Integer toId;
    private Boolean isLeft;
    private String fromText;
    private String toText;
    private String uuid;
    private Integer index;
}
