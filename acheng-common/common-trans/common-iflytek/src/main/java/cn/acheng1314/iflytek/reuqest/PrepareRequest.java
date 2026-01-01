package cn.acheng1314.iflytek.reuqest;

import lombok.Builder;
import lombok.Getter;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/4 20:45
 */

@Getter
@Builder(toBuilder = true)
public class PrepareRequest {
    /**
     * 文件长度（字节）
     */
    private final Integer fileLength;

    /**
     * 文件名称（带后缀）file.wav
     */
    private final String fileName;

    /**
     * 文件分片数目（建议分片大小为10M，若文件<10M，则slice_num=1）
     */
    private final Integer sliceNum;

    /**
     * cn:中英文&中文（默认）en:英文（英文不支持热词）
     */
    private final String languageCode;

//    /**
//     * 垂直领域个性化参数 法院: court 教育: edu  金融: finance 医疗: medical 科技: tech
//     */
//    private final PDEnum pd;

//    /**
//     * 发音人个数
//     */
//    private final Integer speakerNumber;

//    /**
//     * 说话人分离
//     */
//    private final Boolean hasSeperate;

//    /**
//     * 是否需要对转写结果进行敏感词检测
//     */
//    private final Boolean hasSensitive;

//    /**
//     * 需要进行敏感词检测(has_sensitive为true)时必传
//     */
//    private final SensitiveTypeEnum sensitiveType;

//    /**
//     * 敏感词检测类型为1时必传，格式：科大讯飞,语音转写（每个词用英文逗号分割，整个字符串长度不超过256）
//     */
//    private final String keywords;

//    /**
//     * 转写类型 转写类型，默认 0
//     * 0: (标准版，格式: wav,flac,opus,mp3,m4a)
//     * 2: (电话版，已取消)
//     */
//    private String lfAsrType;
}