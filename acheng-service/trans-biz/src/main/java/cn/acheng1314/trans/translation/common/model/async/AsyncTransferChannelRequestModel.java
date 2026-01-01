package cn.acheng1314.trans.translation.common.model.async;

import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.translation.common.model.ChannelRequestModel;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.Getter;
import lombok.Setter;

/**
 * @Title: 渠道基础服务参数请求封装
 * @Author: X-TAN
 * @Date: 2020/4/2 19:07
 */
@Getter
@Setter
public class AsyncTransferChannelRequestModel extends ChannelRequestModel {

    /**
     * 文件OSS公网路径
     */
    private String fileUrl;

    /**
     * 源语言Code
     */
    private String sourcesLanguageCode;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 需要转换的数据-音频
     */
    private byte[] data;

    /**
     * 提供日志打印data
     *
     * @return
     */
    public JSONObject logData() {
        JSONObject logJSON = JSON.parseObject(JSON.toJSONString(this));
        if (getTranslationMode().equals(TranslationModeEnum.ASR)) {
            logJSON.put("data", (data).length);
        }
        return logJSON;
    }
}
