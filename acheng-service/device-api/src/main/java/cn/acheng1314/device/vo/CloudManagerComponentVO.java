package cn.acheng1314.device.vo;

import lombok.Data;

@Data
public class CloudManagerComponentVO {

    private String title;

    private String imgUrl;

    private String apiUrl;

    private Integer type;

    //前端路由字段
    private String routTag;
}
