package cn.acheng1314.dog.model;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class DogDownloadResponse {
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
    private byte[] data;

    public static DogDownloadResponse fail() {
        return DogDownloadResponse.builder()
                .status(Boolean.FALSE)
                .msg("访问接口连接超时")
                .build();
    }

    public static DogDownloadResponse fail(String msg) {
        return DogDownloadResponse.builder()
                .status(Boolean.FALSE)
                .msg(msg)
                .build();
    }
}
