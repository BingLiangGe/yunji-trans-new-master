package cn.acheng1314.trans.mapper;

import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.entity.TransLangStatistics;
import cn.acheng1314.trans.vo.LangTopHistoryVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TransLangStatisticsMapper extends BaseMapper<TransLangStatistics> {

    List<IpLangTopDTO> langStatisticsCountryByDay(@Param("countryCode") String countryCode, @Param("startTime")String startTime, @Param("endTime")String endTime);

    List<IpLangTopDTO> langStatisticsProvinceByDay(@Param("countryCode") String countryCode, @Param("startTime")String startTime, @Param("endTime")String endTime);

    List<IpLangTopDTO> langStatisticsCityByDay(@Param("provinceId") Long provinceId, @Param("startTime")String startTime, @Param("endTime")String endTime);
}
