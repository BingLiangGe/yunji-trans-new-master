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
public class UserWalletConsumeDTO {

    private BigDecimal amount;

    private String userId;

    private String systemCode;

    private String orderNo;
}
