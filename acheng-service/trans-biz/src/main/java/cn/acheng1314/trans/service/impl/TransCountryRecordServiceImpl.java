package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.dto.CountryProvinceCityDTO;
import cn.acheng1314.trans.entity.TransCityRecord;
import cn.acheng1314.trans.entity.TransCountryRecord;
import cn.acheng1314.trans.entity.TransProvinceRecord;
import cn.acheng1314.trans.mapper.TransCountryRecordMapper;
import cn.acheng1314.trans.service.ITransCityRecordService;
import cn.acheng1314.trans.service.ITransCountryRecordService;
import cn.acheng1314.trans.service.ITransProvinceRecordService;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class TransCountryRecordServiceImpl extends ServiceImpl<TransCountryRecordMapper, TransCountryRecord> implements ITransCountryRecordService{

    @Autowired
    private ITransProvinceRecordService transProvinceRecordService;

    @Autowired
    private ITransCityRecordService transCityRecordService;

    @Transactional
    @Override
    public CountryProvinceCityDTO saveCountryProvinceCity(String countryName, String countryCode, String provinceName, String cityName, String lon, String lat) {
        TransCountryRecord country = this.getOne(Wrappers.<TransCountryRecord>lambdaQuery().eq(TransCountryRecord::getCountry, countryName));
        if (country == null){
            country = new TransCountryRecord();
            country.setCode(countryCode);
            country.setCountry(countryName);
            country.setLongitude(lon);
            country.setLatitude(lat);
            this.save(country);
        }
        TransProvinceRecord province = transProvinceRecordService.getOne(Wrappers.<TransProvinceRecord>lambdaQuery().eq(TransProvinceRecord::getProvince, provinceName));
        if (null == province){
            province = new TransProvinceRecord();
            province.setCountryId(country.getId());
            province.setProvince(provinceName);
            province.setLongitude(lon);
            province.setLatitude(lat);
            transProvinceRecordService.save(province);
        }
        TransCityRecord city = transCityRecordService.getOne(Wrappers.<TransCityRecord>lambdaQuery().eq(TransCityRecord::getCity, cityName));
        if (null == city){
            city = new TransCityRecord();
            city.setCity(cityName);
            city.setProvinceId(province.getId());
            city.setLongitude(lon);
            city.setLatitude(lat);
            transCityRecordService.save(city);
        }
        CountryProvinceCityDTO dto = new CountryProvinceCityDTO();
        dto.setCity(city);
        dto.setCountry(country);
        dto.setProvince(province);
        return dto;
    }

    @Override
    public List<TransProvinceRecord> getProvinceListByCode(String countryCode) {
        TransCountryRecord transCountryRecord = this.getOne(Wrappers.<TransCountryRecord>lambdaQuery().eq(TransCountryRecord::getCode, countryCode));
        if (null == transCountryRecord){
            return null;
        }
        return transProvinceRecordService.list(Wrappers.<TransProvinceRecord>lambdaQuery().eq(TransProvinceRecord::getCountryId, transCountryRecord.getId()));
    }

    @Override
    public TransCountryRecord getByCode(String countryCode){
        return this.getOne(Wrappers.<TransCountryRecord>lambdaQuery().eq(TransCountryRecord::getCode, countryCode));
    }

    @Override
    public CountryProvinceCityDTO getCountryProCityByCityName(String cityName) {
        if (StringUtils.isEmpty(cityName)){
            return null;
        }
        TransCityRecord cityRecord = transCityRecordService.getOne(Wrappers.<TransCityRecord>lambdaQuery().eq(TransCityRecord::getCity, cityName));
        if (cityRecord == null){
            return null;
        }
        TransProvinceRecord provinceRecord = transProvinceRecordService.getById(cityRecord.getProvinceId());
        if (null == provinceRecord){
            return null;
        }
        TransCountryRecord countryRecord = this.getById(provinceRecord.getCountryId());
        CountryProvinceCityDTO dto = new CountryProvinceCityDTO();
        dto.setProvince(provinceRecord);
        dto.setCity(cityRecord);
        dto.setCountry(countryRecord);
        return dto;
    }
}
