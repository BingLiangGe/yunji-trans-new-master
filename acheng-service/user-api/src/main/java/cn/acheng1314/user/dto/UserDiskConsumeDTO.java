package cn.acheng1314.user.dto;

import cn.acheng1314.user.enums.UserDiskOperationTypeEnum;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserDiskConsumeDTO {

    private String userId;

    private Integer regionId;

    //消费大小 (kb)
    private BigDecimal consumeSize;

    //业务类型
    private String businessType;

    private String fileId;

    private String type;

}
