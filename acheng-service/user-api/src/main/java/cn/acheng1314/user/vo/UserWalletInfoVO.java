package cn.acheng1314.user.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class UserWalletInfoVO {

    private String userId;

    //余额
    private BigDecimal balance;

    //冻结金额
    private BigDecimal freezeBalance;

    //状态
    private Integer status;
}
