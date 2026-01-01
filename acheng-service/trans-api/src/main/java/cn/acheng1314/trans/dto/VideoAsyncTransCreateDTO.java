package cn.acheng1314.trans.dto;

import lombok.Data;

@Data
public class VideoAsyncTransCreateDTO {

    private String ossUrl;

    private String userAccount;

    private Integer langId;

    private String fileType;

}
