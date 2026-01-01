package cn.acheng1314.user.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

@Data
public class UserDiskConfigAddDTO {

    @NotNull(message = "请选择渠道")
    private Integer regionId;

    @NotNull(message = "网盘默认大小不能为空")
    private BigDecimal size;

}
