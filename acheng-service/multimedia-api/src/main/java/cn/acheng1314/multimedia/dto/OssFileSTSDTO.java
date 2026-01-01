package cn.acheng1314.multimedia.dto;

import lombok.Data;

@Data
public class OssFileSTSDTO {

    private String accessKeyId;

    private String accessKeySecret;

    private String securityToken;

    private String requestId;

    private String folder;

    private String ossUrl;

    private String bucket;
}
