package cn.acheng1314.aliyun.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.stream.Stream;

/**
 * @Title: 阿里云异步转写状态类
 * @Author: X-TAN
 * @Date: 2020/6/9 22:23
 */
@Getter
@AllArgsConstructor
public enum AliYunAsyncTransferStatusEnum {

    SUCCESS(21050000, "成功"),
    RUNNING(21050001, "录音文件识别任务运行中"),
    QUEUEING(21050002, "录音文件识别任务排队中"),
    SUCCESS_WITH_NO_VALID_FRAGMENT(21050003, "识别结果查询接口调用成功，但是没有识别到语音"),
    USER_BIZDURATION_QUOTA_EXCEED(41050001, "单日时间超限"),
    FILE_DOWNLOAD_FAILED(41050002, "文件下载失败"),
    FILE_CHECK_FAILED(41050003, "文件格式错误"),
    FILE_TOO_LARGE(41050004, "文件过大"),
    FILE_NORMALIZE_FAILED(41050005, "文件归一化失败"),
    FILE_PARSE_FAILED(41050006, "文件解析失败"),
    MKV_PARSE_FAILED(41050007, "MKV解析失败"),
    UNSUPPORTED_SAMPLE_RATE(41050008, "采样率不匹配"),
    UNSUPPORTED_ASR_GROUP(41050009, "ASR分组不支持"),
    FILE_TRANS_TASK_EXPIRED(41050010, "录音文件识别任务过期"),
    REQUEST_INVALID_FILE_URL_VALUE(41050011, "请求file_link参数非法"),
    REQUEST_INVALID_CALLBACK_VALUE(41050012, "请求callback_url参数非法"),
    REQUEST_PARAMETER_INVALID(41050013, "请求参数无效"),
    REQUEST_EMPTY_APPKEY_VALUE(41050014, "请求参数appkey值为空"),
    REQUEST_APPKEY_UNREGISTERED(41050015, "请求参数appkey未注册"),
    RAM_CHECK_FAILED(41050021, "RAM检查失败"),
    CONTENT_LENGTH_CHECK_FAILED(41050023, "content-length 检查失败"),
    FILE_404_NOT_FOUND(41050024, "需要下载的文件不存在"),
    FILE_403_FORBIDDEN(41050025, "没有权限下载需要的文件"),
    FILE_SERVER_ERROR(41050026, "请求的文件所在的服务不可用"),
    INTERNAL_ERROR(51050000, "内部通用错误"),
    VAD_FAILED(51050001, "VAD失败"),
    RECOGNIZE_FAILED(51050002, "内部alisr识别失败"),
    RECOGNIZE_INTERRUPT(51050003, "内部alisr识别中断"),
    OFFER_INTERRUPT(51050004, "内部写入队列中断"),
    FILE_TRANS_TIMEOUT(51050005, "内部整体超时失败"),
    FRAGMENT_FAILED(51050006, "内部分断失败");


    /**
     * 状态码
     */
    private final Integer code;

    /**
     * 状态描述
     */
    private final String desc;


    public static AliYunAsyncTransferStatusEnum getEnum(Integer code) {
        return Stream.of(AliYunAsyncTransferStatusEnum.values()).filter(item -> item.getCode().equals(code)).findFirst().orElse(null);
    }
}
