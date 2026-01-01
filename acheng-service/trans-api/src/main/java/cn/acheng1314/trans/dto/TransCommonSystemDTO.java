package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.tag.*;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;


@Data
public class TransCommonSystemDTO {

    @ApiModelProperty(required = true, value = "每页条数", example = "15")
    @NotNull(message = "列表查询必须有每页条数！", groups = {PageQuery.class})
    private Long pageSize;

    @ApiModelProperty(required = true, value = "页码", example = "1")
    @NotNull(message = "列表查询必须有页码！", groups = {PageQuery.class})
    private Long pageNum;

    @NotNull(message = "id不能为空", groups = {Update.class, Delete.class})
    private Long id;

    @NotNull(message = "渠道ID不能为空", groups = {AdminAdd.class})
    private Long regionId;

    @NotBlank(message = "渠道名称不能为空", groups = AdminAdd.class)
    private String regionName;

    @NotBlank(message = "设备编号不能为空", groups = {AppAdd.class, Query.class})
    private String deviceTag;

    @NotBlank(message = "翻译文本不能为空", groups = {Add.class, Update.class})
    private String transContent;

    @NotNull(message = "原语言id不能为空", groups = {Add.class, Query.class})
    private Integer fromId;

    //原语言名称
    private String fromName;

    //使用类型 0:快捷用语  1:常用问答
    @NotNull(message = "使用类型不能为空", groups = {Add.class, Query.class})
    private Integer useType;
}
