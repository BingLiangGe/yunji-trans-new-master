package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransStatistics;
import cn.acheng1314.trans.vo.TransStatisticsByDayVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.List;

public interface ITransStatisticsService extends IService<TransStatistics> {

    List<TransStatisticsByDayVO> statisticsCountryByDay(String startTime, String endTime, String countryCode);

    List<TransStatisticsByDayVO> statisticsProvinceByDay(String startTime, String endTime, Integer provinceId);
}
