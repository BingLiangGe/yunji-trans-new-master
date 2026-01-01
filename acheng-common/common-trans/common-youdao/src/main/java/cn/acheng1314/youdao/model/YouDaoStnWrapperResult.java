package cn.acheng1314.youdao.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 有道实时转写 返回数据
 */
@Data
public class YouDaoStnWrapperResult implements Serializable {


    /**
     * result : {"transPattern":"stream","segId":0,"bg":600,"context":"你","from":"zh-CHS","tranContent":"you","to":"en","partial":true,"ed":720}
     * RequestId : 00afab33-57df-44e4-8312-d13eb04266e9
     * errorCode : 0
     * action : recognition
     */

    private YouDaoStnResult result;
    private String RequestId;
    private String errorCode;
    private String action;

}
