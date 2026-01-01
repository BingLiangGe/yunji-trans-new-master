package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class WSBindingPageDTO {

    @NotNull(message = "列表查询必须有每页条数")
    private Long pageSize;

    @NotNull(message = "列表查询必须有页码")
    private Long pageNum;

    private String group;

    private String topic;
}
