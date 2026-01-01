package cn.acheng1314.trans.service;

import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.entity.TransLangStatistics;
import com.baomidou.mybatisplus.extension.service.IService;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ITransLangStatisticsService extends IService<TransLangStatistics> {

    //国家语言使用历史记录排行榜
    List<IpLangTopDTO> langStatisticsCountryByDay(String countryCode, String startTime, String endTime);

    //省份语言使用历史记录排行榜
    List<IpLangTopDTO> langStatisticsProvinceByDay(String countryCode, String startTime, String endTime);

    //市区语言使用历史记录排行榜
    List<IpLangTopDTO> langStatisticsCityByDay(Long provinceId, String startTime, String endTime);
}
