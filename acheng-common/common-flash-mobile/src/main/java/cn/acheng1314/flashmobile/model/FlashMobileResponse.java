package cn.acheng1314.flashmobile.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class FlashMobileResponse {

    private Boolean success;

    private String message;

    private String mobile;

    private String data;

    private String tradeNo;

    //是否收费，枚举值：1:收费/0:不收费
    private Integer chargeStatus;
}
