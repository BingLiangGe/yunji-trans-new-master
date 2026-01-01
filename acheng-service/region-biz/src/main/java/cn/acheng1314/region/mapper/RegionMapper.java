package cn.acheng1314.region.mapper;

import cn.acheng1314.region.dto.RegionPageDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.vo.RegionVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 渠道信息操作映射
 *
 * @author cheng
 */
@Repository
public interface RegionMapper extends BaseMapper<Region> {

    /**
     * 查询分页
     *
     * @param dto
     * @param page
     * @return
     */
    IPage<RegionVO> selectRegionPage(Page<RegionVO> page, @Param("dto") RegionPageDTO dto);

}
