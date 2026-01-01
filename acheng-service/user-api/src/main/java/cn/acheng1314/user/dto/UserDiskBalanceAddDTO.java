package cn.acheng1314.user.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class UserDiskBalanceAddDTO {

    private String userId;

    private Integer regionId;

    private BigDecimal addSize;

}
