package cn.acheng1314.trans.enums;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.trans.vo.WSServerVO;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Getter
public enum WebSocketServerEnum {

    /**
     * 文本翻译
     */
    tt("文本翻译", AppSystemCodeEnum.TT),

    /**
     * 文本转语音，压缩
     */
    tts("文本转语音", AppSystemCodeEnum.ATS),

    /**
     * 语音转文本，压缩
     */
    asr("语音转文本", AppSystemCodeEnum.ASR),

    trans_asr_warm_up("ASR预热", AppSystemCodeEnum.AWU),

    /**
     * 语音转语音
     */
    ats("语音转语音", AppSystemCodeEnum.ATS),

    /**
     * 语音实时转文本
     */
    stn("实时转写", AppSystemCodeEnum.STN),

    /**
     * 语音实时转文本
     */
    cw("常用语", null),

    /**
     * 图片翻译
     */
    ocr("照片翻译", AppSystemCodeEnum.OCR),

    /**
     * 心跳ping数据
     */
    ping("心跳", null),

    /**
     * asr预热
     */
    asr_warm_up("asr预热", null),

    /**
     * 支付
     */
    pay("订单支付", null),
    /**
     *
     */
    quick("快捷消息", null),

    /**
     * 绑定
     */
    binding("设备绑定", null),

    /**
     * 解绑
     */
    unbinding("设备解绑", null),

    p2p("点对点通信", null),

    ts("tt+tts组合", null),
    at("asr+tt组合", null),

    /**
     * tts音频返回url
     */
    tts_url("文本转语音", null);

    private final String value;

    private final AppSystemCodeEnum codeEnum;

    WebSocketServerEnum(String value, AppSystemCodeEnum codeEnum) {
        this.value = value;
        this.codeEnum = codeEnum;
    }

    public static WebSocketServerEnum getEnum(String code) {
        return Stream.of(WebSocketServerEnum.values())
                .filter(item -> item.name().equalsIgnoreCase(code)).findFirst()
                .orElseThrow(() -> new BusinessException("未找到对应服务"));
    }

    public static List<WSServerVO> getList() {
        List<WSServerVO> wsServerVOS = new ArrayList<>();
        WebSocketServerEnum[] values = WebSocketServerEnum.values();
        for (WebSocketServerEnum value : values) {
            WSServerVO wsServerVO = new WSServerVO();
            wsServerVO.setName(value.name());
            wsServerVO.setValue(value.getValue());
            wsServerVOS.add(wsServerVO);
        }
        return wsServerVOS;
    }
}
