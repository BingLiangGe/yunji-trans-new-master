package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class VipConfigTemporaryPageDTO {

    @NotNull(message = "分页大小不能为空")
    private Long pageSize;

    @NotNull(message = "页码数不能为空")
    private Long pageNum;

    private Integer regionId;

    private Integer deviceTypeId;
}
