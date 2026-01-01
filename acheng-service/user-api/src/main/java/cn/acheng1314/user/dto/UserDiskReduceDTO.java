package cn.acheng1314.user.dto;

import cn.acheng1314.user.enums.UserDiskOperationTypeEnum;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 网盘总容量减少DTO
 */
@Data
public class UserDiskReduceDTO {

    private String userId;

    private Integer regionId;

    private BigDecimal reduceSize;

    private String fileId;

    private String businessType;

    private UserDiskOperationTypeEnum operationTypeEnum;
}
