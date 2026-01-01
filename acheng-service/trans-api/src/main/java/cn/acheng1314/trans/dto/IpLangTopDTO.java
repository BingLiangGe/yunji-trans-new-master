package cn.acheng1314.trans.dto;

import lombok.Data;

@Data
public class IpLangTopDTO {

    //国家code
    private String countryCode;

    //国家名称
    private String countryName;

    //省份id
    private Long provinceId;

    //省份名称
    private String provinceName;

    private Long cityId;

    private String cityName;

    //源语言id
    private String fromLangId;

    //源语言名称
    private String fromLangName;

    //目标语言id
    private String toLangId;

    //目标语言名称
    private String toLangName;

    //分数
    private Integer score;
}
