package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.entity.TransVipPrice;
import lombok.Data;

@Data
public class VipConfigAddDTO {

    private Integer regionId;

    private String deviceTypeIds;

    /**
     * 会员价格 jsonArray字符串
     *
     * @see TransVipPrice
     */
    private String transVipPrices;

    /**
     * vip服务配置信息 jsonArray字符串
     *
     * @see TransVipConfigDetails
     */
    private String vipConfigDetails;

    /**
     * 普通用户服务配置信息 jsonArray字符串
     *
     * @see TransVipConfigDetails
     */
    private String normalConfigDetails;

}
