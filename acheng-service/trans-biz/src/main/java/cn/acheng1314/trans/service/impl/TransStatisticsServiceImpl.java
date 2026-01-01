package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransStatistics;
import cn.acheng1314.trans.mapper.TransStatisticsMapper;
import cn.acheng1314.trans.service.ITransStatisticsService;
import cn.acheng1314.trans.vo.TransStatisticsByDayVO;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransStatisticsServiceImpl extends ServiceImpl<TransStatisticsMapper, TransStatistics> implements ITransStatisticsService {

    @Resource
    private TransStatisticsMapper transStatisticsMapper;

    @Override
    public List<TransStatisticsByDayVO> statisticsCountryByDay(String startTime, String endTime, String countryCode) {
        return transStatisticsMapper.statisticsCountryByDay(startTime, endTime, countryCode);
    }

    @Override
    public List<TransStatisticsByDayVO> statisticsProvinceByDay(String startTime, String endTime, Integer provinceId) {
        return transStatisticsMapper.statisticsProvinceByDay(startTime, endTime, provinceId);
    }
}
