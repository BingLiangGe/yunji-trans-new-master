package cn.acheng1314.trans.translation.common.model;

import acheng1314.cn.enums.AudioFormatEnum;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.wangyou.enums.SendAsrTypeEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Title: 渠道响应对象
 * @Author: X-TAN
 * @Date: 2020/4/3 15:26
 */
@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class ChannelResponseModel {
    /**
     * 请求流水号
     */
    private String requestId;

    /**
     * 是否成功 该标识为true一定表示翻译成功
     */
    private Boolean success;

    /**
     * 渠道方返回的code
     * 当success = false的时候
     * 当code为空的时候代表的是系统出现的错误
     * code不为空代表的是渠道返回的错误
     */
    private String code;

    /**
     * success标识为false的时候会有异常信息
     */
    private String msg;

    /**
     * 音频和文本只会存在一个
     * 都属于结果内容
     * 文本
     */
    private String text;

    /**
     * 音频和文本只会存在一个
     * 都属于结果内容
     */
    private byte[] voice;

    /**
     * 翻译者
     */
    private TranslatorNameEnum translatorName;

    /**
     * 返回音频格式
     */
    private AudioFormatEnum audioFormatEnum;

    /**
     * 翻译服务名
     */
    private TranslationModeEnum mode;

    /**
     * 翻译使用的渠道配置参数体Id
     */
    private Integer channelParamPropertyId;

    /**
     * 翻译时长/ms
     */
    private Long time;


    /**
     * asr传输类型，默认为结束，当与第三方连接为WS时，会返回START DOING END
     */
    private SendAsrTypeEnum sendAsrTypeEnum = SendAsrTypeEnum.END;

    /**
     * 构建成功返回参数
     *
     * @param request 请求参数
     * @param params  本次翻译使用的渠道参数配置
     * @param result  返回的翻译结果
     * @return
     */
    public static ChannelResponseModel success(ChannelRequestModel request, ChannelRequestParamsModel params, Object result) {
        ChannelResponseModel model = ChannelResponseModel.builder()
                .requestId(request.getRequestId())
                .msg("成功")
                .translatorName(request.getTranslatorName())
                .channelParamPropertyId(params.getParams().getId())
                .mode(request.getTranslationMode())
                .audioFormatEnum(request.getAudioFormat())
                .success(true)
                .build();

        if (result instanceof String) {
            model.setText(result.toString());
        } else {
            model.setVoice((byte[]) result);
        }

        return model;
    }

    /**
     * 如果没有使用@property注解的可以使用这个返回成功结果
     *
     * @param request 请求参数
     * @return
     */
    public static ChannelResponseModel success(ChannelRequestModel request, Object result) {
        ChannelResponseModel model = ChannelResponseModel.builder()
                .requestId(request.getRequestId())
                .msg("成功")
                .translatorName(request.getTranslatorName())
                .mode(request.getTranslationMode())
                .audioFormatEnum(request.getAudioFormat())
                .success(true)
                .build();
        if (result instanceof String) {
            model.setText(result.toString());
        } else {
            model.setVoice((byte[]) result);
        }

        return model;
    }

    /**
     * 构建失败返回参数
     *
     * @param request   请求参数
     * @param params    本次翻译使用的渠道参数配置
     * @param errorCode 渠道返回的失败code
     * @param msg       渠道返回的异常消息
     * @return
     */
    public static ChannelResponseModel fail(ChannelRequestModel request, ChannelRequestParamsModel params, String errorCode, String msg) {

        return ChannelResponseModel.builder()
                .requestId(request.getRequestId())
                .code(errorCode)
                .msg(msg)
                .mode(request.getTranslationMode())
                .translatorName(request.getTranslatorName())
                .audioFormatEnum(request.getAudioFormat())
                .channelParamPropertyId(params.getParams().getId())
                .success(false)
                .build();
    }

    /**
     * 构建失败返回参数
     *
     * @param request 请求参数
     * @param params  本次翻译使用的渠道参数配置
     * @return
     */
    public static ChannelResponseModel fail(ChannelRequestModel request, ChannelRequestParamsModel params) {
        return fail(request, params, null, "失败");
    }

    /**
     * 如果没有使用@property注解的可以使用这个返回失败结果
     *
     * @param request 请求参数
     * @param msg     错误消息
     * @return
     */
    public static ChannelResponseModel fail(ChannelRequestModel request, String msg) {
        return ChannelResponseModel.builder()
                .requestId(request.getRequestId())
                .msg(msg)
                .mode(request.getTranslationMode())
                .translatorName(request.getTranslatorName())
                .success(false)
                .build();
    }

    /**
     * 如果没有使用@property注解的可以使用这个返回失败结果
     *
     * @param request 请求参数
     * @return
     */
    public static ChannelResponseModel fail(ChannelRequestModel request) {
        return fail(request, "翻译失败");
    }

    /**
     * 提供日志打印data
     *
     * @return
     */
    public JSONObject logData() {
        JSONObject logJSON = JSON.parseObject(JSON.toJSONString(this));
        if (mode.equals(TranslationModeEnum.TTS)) {
            if (voice != null) {
                logJSON.put("voice", voice.length);
            }
        }
        return logJSON;
    }
}
