package cn.acheng1314.trans.dto.ws;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@AllArgsConstructor
@NoArgsConstructor
@Data
public class STNModel {

    //文本顺序
    private Integer segId;

    private String flag;

    private String data;

    private Integer fromId;

    private Integer toId;

    //是否已经修正完成，true 是，false 否
    private Boolean partial;

    //目标语言识别结果，字符串
    private String aim;

    //音频流格式
    private String audioFormat;

    /**
     * 是否加密 默认false
     */
    private Boolean encrypt = Boolean.FALSE;
}
