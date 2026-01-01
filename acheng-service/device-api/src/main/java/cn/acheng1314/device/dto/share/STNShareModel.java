package cn.acheng1314.device.dto.share;


import lombok.Data;

/**
 * 同声传译分享model
 */
@Data
public class STNShareModel {
    private Long time;
    private String fromText;
    private String toText;
    private String sessionId;

}
