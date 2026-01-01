package cn.acheng1314.aliyun.model;

import cn.acheng1314.aliyun.enums.OSSYunJiSpeechFolderEnum;
import lombok.Builder;
import lombok.Getter;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/9 20:55
 */
@Getter
@Builder
public class OSSUrlGetRequestParams {

    /**
     * 文件存放的key
     */
    private final String key;

    /**
     * 存放文件的文件夹
     */
    private final OSSYunJiSpeechFolderEnum folder;

    /**
     * 时间
     */
    private final Integer time;

    /**
     * 是否执行完该获取文件路径方法
     * 结束本次OSS服务
     */
    private final Boolean shutDown;

}
