package cn.acheng1314.user.dto;

import cn.acheng1314.user.enums.UserDiskOperationTypeEnum;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 网盘扩容DTO
 */
@Data
public class UserDiskExpandDTO {

    private String userId;

    private Integer regionId;

    private BigDecimal expandSize;

    private String fileId;

    private String businessType;

    private UserDiskOperationTypeEnum operationTypeEnum;
}
