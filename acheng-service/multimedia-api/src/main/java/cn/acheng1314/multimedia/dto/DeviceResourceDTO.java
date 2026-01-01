package cn.acheng1314.multimedia.dto;

import cn.acheng1314.multimedia.tag.Add;
import cn.acheng1314.multimedia.tag.Delete;
import cn.acheng1314.multimedia.tag.Query;
import cn.acheng1314.multimedia.tag.Update;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DeviceResourceDTO implements Serializable {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！", groups = {Query.class})
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！", groups = {Query.class})
    private Long pageNum;

    @NotBlank(message = "ID不能为空", groups = {Delete.class, Update.class})
    private String id;

    @NotBlank(message = "渠道ID不能为空", groups = {Add.class, Update.class})
    private String regionId;

    //资源标题
    private String title;

    //资源URL
    @NotBlank(message = "资源URL不能为空", groups = {Add.class, Update.class})
    private String url;

    //文件类型 1=图片 2=视频 3=音频 4=apk
    @NotNull(message = "资源类型不能为空", groups = {Add.class, Update.class})
    private Integer type;

    //资源描述
    private String depict;

    //首页标识
    private Integer homeFlag;

    //资源状态，1为正常上架，0为下架
    private Integer resourceStatus;

    //排序值
    private Integer sort;

    private String authId;

    private Integer authStatus;

}
