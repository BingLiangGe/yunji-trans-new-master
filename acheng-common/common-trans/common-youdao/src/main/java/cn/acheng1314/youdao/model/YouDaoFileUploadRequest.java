package cn.acheng1314.youdao.model;

import lombok.Builder;
import lombok.Getter;

import java.io.Serializable;

@Getter
@Builder
public class YouDaoFileUploadRequest implements Serializable {

    private final String appKey;

    private final String appSecret;

    private final String host;

    private final String file;

    private final String fileName;

    private final String fileType;

    private final String langFrom;

    private final String langTo;

}
