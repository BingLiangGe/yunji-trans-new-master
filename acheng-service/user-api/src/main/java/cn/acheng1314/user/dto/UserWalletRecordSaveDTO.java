package cn.acheng1314.user.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UserWalletRecordSaveDTO {

    private String id;

    private String orderNo;

    private Long orderId;

    private String deviceTag;

    private Integer regionId;

    private String userId;

    private String businessType;

    private BigDecimal balance;

    private BigDecimal payCoin;

    private String status;

    private String operation;
}
