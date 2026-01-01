package cn.acheng1314.trans.vo;

import lombok.Data;

@Data
public class TransStatisticsByDayVO {

    private String country;

    private String province;

    private String city;

    private String scoreSum;

    private String createTime;
}
