package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.entity.TransLangStatistics;
import cn.acheng1314.trans.mapper.TransLangStatisticsMapper;
import cn.acheng1314.trans.service.ITransLangStatisticsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

@Service
public class TransLangStatisticsServiceImpl extends ServiceImpl<TransLangStatisticsMapper, TransLangStatistics> implements ITransLangStatisticsService {

    @Resource
    private TransLangStatisticsMapper transLangStatisticsMapper;

    @Override
    public List<IpLangTopDTO> langStatisticsCountryByDay(String countryCode, String startTime, String endTime) {
        return transLangStatisticsMapper.langStatisticsCountryByDay(countryCode, startTime, endTime);
    }

    @Override
    public List<IpLangTopDTO> langStatisticsProvinceByDay(String countryCode, String startTime, String endTime) {
        return transLangStatisticsMapper.langStatisticsProvinceByDay(countryCode, startTime, endTime);
    }

    @Override
    public List<IpLangTopDTO> langStatisticsCityByDay(Long provinceId, String startTime, String endTime) {
        return transLangStatisticsMapper.langStatisticsCityByDay(provinceId, startTime, endTime);
    }
}
