package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.time.LocalDateTime;

@Data
public class TransVipConfigPageDTO {

    @NotNull(message = "分页大小不能为空")
    private Long pageSize;

    @NotNull(message = "页码数不能为空")
    private Long pageNum;

    private Integer id;

    private String regionId;

    private String deviceTypeId;

    private String systemCode;

    private LocalDateTime createTime;

    private String serviceCode;
}
