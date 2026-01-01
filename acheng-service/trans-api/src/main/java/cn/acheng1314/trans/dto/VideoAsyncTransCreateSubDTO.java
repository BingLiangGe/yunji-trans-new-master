package cn.acheng1314.trans.dto;

import lombok.Data;

@Data
public class VideoAsyncTransCreateSubDTO {

    private String ossUrl;

    private Integer targetLangId;

    private Integer sourceLangId;

    private String userAccount;

    private String orderNo;

}
