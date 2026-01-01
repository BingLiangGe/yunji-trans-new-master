package cn.acheng1314.trans.dto;

import cn.acheng1314.trans.entity.TransCityRecord;
import cn.acheng1314.trans.entity.TransCountryRecord;
import cn.acheng1314.trans.entity.TransProvinceRecord;
import lombok.Data;

@Data
public class CountryProvinceCityDTO {

    private TransCountryRecord country;

    private TransProvinceRecord province;

    private TransCityRecord city;
}
