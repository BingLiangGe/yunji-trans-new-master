package cn.acheng1314.sms.entity;

import com.alibaba.fastjson.annotation.JSONField;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 赛邮短信回馈实体
 */
@Data
public class SubMailInterSmsBean implements Serializable {

    /**
     * status : success
     * send_id : 0a1e5d1266fa85a0ab807f012b0362d5
     * fee : 0.736
     * account_balance : 499.486
     */

    private String status;
    @JSONField(name = "send_id")
    private String sendId;
    private BigDecimal fee;
    @JSONField(name = "account_balance")
    private String accountBalance;

    /**
     * 获取是否发送成功
     *
     * @return
     */
    public boolean isOk() {
        return "success".equalsIgnoreCase(status);
    }
}
