package cn.acheng1314.app.vo;

import lombok.Data;

@Data
public class BindingDeviceVO {

    private String mobile;

    private String code;

    private String deviceTag;

    //是否需要异步推送
    private boolean needPush = false;
}
