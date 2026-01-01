package cn.acheng1314.trans.vo;

import lombok.Data;

@Data
public class LangTopHistoryVO {

    private String countryCode;

    private Long provinceId;

    private Long cityId;

    /**
     * @see cn.acheng1314.trans.enums.AreaTypeEnum
     */
    private String areaType;

    private String startDate;

    private String endDate;
}
