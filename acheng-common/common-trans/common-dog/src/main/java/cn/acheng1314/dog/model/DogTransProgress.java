package cn.acheng1314.dog.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class DogTransProgress {

    /**
     * 查询状态
     */
    private final Boolean status;

    /**
     * 查询失败返回的消息
     */
    private final String msg;

    /**
     * 翻译id 通过该id可查询翻译进度等
     */
    private String tid;

    /**
     * 文件名
     */
    private String title;

    /**
     * 文件类型
     */
    private String docType;

    /**
     * 源语言
     */
    private String fromLan;

    /**
     * 目标语言
     */
    private String toLan;

    /**
     * 翻译进度
     */
    private String percent;

    /**
     * 文件页数
     */
    private Integer pageCount;

    /**
     * 翻译状态
     */
    private String dataStatus;

    /**
     * 进度说明
     */
    private String dataMsg;

    private String createTime;

    private String updateTime;

    public static DogTransProgress fail() {
        return DogTransProgress.builder()
                .status(Boolean.FALSE)
                .msg("访问接口连接超时")
                .build();
    }

    public static DogTransProgress fail(String msg) {
        return DogTransProgress.builder()
                .status(Boolean.FALSE)
                .msg(msg)
                .build();
    }
}
