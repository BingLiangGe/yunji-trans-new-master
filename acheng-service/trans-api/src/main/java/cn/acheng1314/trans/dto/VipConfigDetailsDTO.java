package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.entity.TransVipConfig;
import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.entity.TransVipPrice;
import com.alibaba.fastjson.JSONArray;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class VipConfigDetailsDTO {

    private Integer configId;

    private Integer regionId;

    private String deviceTypeIds;

    /**
     * 会员价格 json字符串
     *
     * @see cn.acheng1314.trans.entity.TransVipPrice
     */
    private String transVipPrices;

    /**
     * vip服务配置信息 json字符串
     *
     * @see cn.acheng1314.trans.entity.TransVipConfigDetails
     */
    private String vipConfigDetails;

    private String normalConfigDetails;

}
