package cn.acheng1314.operator.dto;

import lombok.Data;

@Data
public class CloudManagerBannerQueryDTO {

    private String deviceTag;

    //类型 VIP：会员服务 INDEX：首页
    private String type;
}
