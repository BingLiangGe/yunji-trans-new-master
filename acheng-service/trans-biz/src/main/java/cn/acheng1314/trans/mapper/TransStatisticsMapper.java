package cn.acheng1314.trans.mapper;

import cn.acheng1314.trans.entity.TransStatistics;
import cn.acheng1314.trans.vo.TransStatisticsByDayVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TransStatisticsMapper extends BaseMapper<TransStatistics> {

    List<TransStatisticsByDayVO> statisticsCountryByDay(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("countryCode") String countryCode);

    List<TransStatisticsByDayVO> statisticsProvinceByDay(@Param("startTime") String startTime, @Param("endTime") String endTime, @Param("provinceId") Integer provinceId);

}
