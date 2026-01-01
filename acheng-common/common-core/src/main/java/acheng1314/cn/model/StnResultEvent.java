package acheng1314.cn.model;

import acheng1314.cn.enums.StnStatusEnum;
import lombok.Data;

import java.io.Serializable;

/**
 * 实时语音翻译识别 响应事件
 */
@Data
public class StnResultEvent implements Serializable {

    /**
     * asr识别出来的源文本
     */
    private String source;

    /**
     * asr识别的源文本翻译成的 译文
     */
    private String aim;

    /**
     * 状态
     */
    private StnStatusEnum status;

    /**
     * 请求唯一标识
     */
    private String tag;

    /**
     * 顺序
     */
    private Integer segId;

    /**
     * 是否已经修正完成
     */
    private Boolean partial;
}
