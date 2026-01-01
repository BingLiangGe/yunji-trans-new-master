package cn.acheng1314.trans.service;

import cn.acheng1314.trans.dto.CountryProvinceCityDTO;
import cn.acheng1314.trans.entity.TransCountryRecord;
import cn.acheng1314.trans.entity.TransProvinceRecord;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;
import java.util.Map;

public interface ITransCountryRecordService extends IService<TransCountryRecord> {

    CountryProvinceCityDTO saveCountryProvinceCity(String countryName, String countryCode, String provinceName, String cityName, String lon, String lat);

    List<TransProvinceRecord> getProvinceListByCode(String countryCode);

    TransCountryRecord getByCode(String countryCode);

    CountryProvinceCityDTO getCountryProCityByCityName(String cityName);
}
