package cn.acheng1314.operator.mapper;

import cn.acheng1314.operator.entity.ActivityDetailInfo;
import cn.acheng1314.operator.vo.ActivityDetailInfoRegionVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ActivityDetailInfoMapper extends BaseMapper<ActivityDetailInfo> {

    /**
     * 根据区域id和设备类型id查询活动信息
     *
     * @param regionId
     * @param deviceTypeIds
     * @return
     */
    List<ActivityDetailInfoRegionVO> selectInfoByRegionIdAndTypeIds(@Param("regionId") Integer regionId, @Param("deviceTypeIds") Integer[] deviceTypeIds);
}
