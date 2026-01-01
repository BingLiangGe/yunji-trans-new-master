package cn.acheng1314.trans.vo;

import lombok.Data;

import java.util.List;

/**
 * 用户会员套餐配置
 */
@Data
public class TransUserVipConfigVO {

    //会员配置
    private List<TransVipConfigDetailsListVO> vipConfigs;

    //普通用户配置
    private List<TransVipConfigDetailsListVO> normalConfigs;

}
