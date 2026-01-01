package cn.acheng1314.trans.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TransVipConfigDTO {

    private Integer id;

    private Integer regionId;   //渠道id

    private Integer vipId;      //vipId 用户 会员 临时会员都包含在里面

    private String userServiceCodes;    //服务ids

    private String vipDeviceTypeIds;//设备类型ids

    private BigDecimal oneMonthPrice;    //一个月价格

    private BigDecimal threeMonthPrice;    //三个月价格

    private BigDecimal sixMonthPrice;    //六个月价格

    private BigDecimal twelveMonthPrice;    //十二个月价格

    private boolean isDefaultPrice;     //是否使用默认价格 0-false 1-true

    private boolean isDefaultVipConfig;     //是否使用默认价格 0-false 1-true

    private boolean isDefaultUserConfig;     //是否使用默认价格 0-false 1-true

}
