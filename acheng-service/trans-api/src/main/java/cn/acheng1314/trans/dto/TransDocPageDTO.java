package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class TransDocPageDTO {

    @NotNull(message = "页码不能为空")
    private Long pageNum;

    @NotNull(message = "每页数量不能为空")
    private Long pageSize;
}
