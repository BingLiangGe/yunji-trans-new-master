package cn.acheng1314.user.dto;

import cn.acheng1314.user.enums.UserWalletCoinTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data
public class UserWalletCoinDTO {

    //用户id
    private String userId;

    //金额
    private BigDecimal amt;

    /**
     * 冻结金额
     */
    private BigDecimal freezeBalance;

    /**
     * 操作类型 CONSUME：消费  TOP_UP：充值  FREEZE_COIN：冻结金额
     * @see cn.acheng1314.user.enums.UserWalletCoinTypeEnum
     */
    private UserWalletCoinTypeEnum type;

    /**
     * 业务类型
     * @see cn.acheng1314.device.enums.AppSystemCodeEnum
     */
    private String sysCode;

    private String orderNo;

    /**
     * 订单状态
     * @see cn.acheng1314.device.constant.PayStatusEnum
     */
    private String status;

}
