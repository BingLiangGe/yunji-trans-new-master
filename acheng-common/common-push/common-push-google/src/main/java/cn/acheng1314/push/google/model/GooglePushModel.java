package cn.acheng1314.push.google.model;

import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
public class GooglePushModel {

    //推送设备
    private List<String> tokens;

    //标题
    private String title;

    //内容
    private String message;

    //图片
    private String imgUrl;

    //自定义字段
    private Map<String, String> data;

    //推送计数器
    private int times = 0;
}
