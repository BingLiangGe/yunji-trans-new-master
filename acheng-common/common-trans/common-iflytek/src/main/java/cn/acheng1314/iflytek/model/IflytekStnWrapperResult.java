package cn.acheng1314.iflytek.model;

import lombok.Data;

import java.io.Serializable;

/**
 * 有道实时转写 返回数据
 */
@Data
public class IflytekStnWrapperResult implements Serializable {


    /**
     * {
     * "action":"started",
     * "code":"0",
     * "data":"",
     * "desc":"success",
     * "sid":"rta0000000a@ch312c0e3f63609f0900"
     * }
     */

    private String data;
    private String desc;
    private String sid;
    private String code;
    private String action;

}
