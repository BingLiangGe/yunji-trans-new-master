package cn.acheng1314.dog.model;

import acheng1314.cn.model.IpAddressResponse;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class DogUploadResponse {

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

    public static DogUploadResponse fail() {
        return DogUploadResponse.builder()
                .status(Boolean.FALSE)
                .msg("翻译失败")
                .build();
    }

    public static DogUploadResponse fail(String msg) {
        return DogUploadResponse.builder()
                .status(Boolean.FALSE)
                .msg(msg)
                .build();
    }
}
