package cn.acheng1314.system.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("按钮包装信息")
public class ButtonTreeVO implements Serializable {


    private Integer id;

    private String name;

    private String permission;

    private Integer parentId;

    private String icon;

    private String uri;

    private Integer sort;

    private Integer type;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

    private boolean checked;




}
