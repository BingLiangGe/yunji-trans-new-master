package cn.acheng1314.trans.translation.common.model.async;

import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import lombok.Builder;
import lombok.Getter;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/8 10:47
 */
@Getter
@Builder(toBuilder = true)
public class AsyncTransferRequestModel {

    /**
     * 任务id
     */
    private final String taskId;

    /**
     * 设备编号
     */
    private final String deviceTag;

    /**
     * oss的文件key
     */
    private final OSSYunJiSpeechFolderEnum folder;

    /**
     * oss的文件key
     */
    private final String key;

    /**
     * 服务商的oss地域地址
     */
    private final String endpoint;

    /**
     * 语言id
     */
    private final Integer languageId;

    /**
     * 文件格式
     */
    private final String audioFormat;
}
