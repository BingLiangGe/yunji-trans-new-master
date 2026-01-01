package cn.acheng1314.device.mapper;

import cn.acheng1314.device.dto.ServeDocPageDTO;
import cn.acheng1314.device.entity.ServeDoc;
import cn.acheng1314.device.vo.ServiceDocVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 文档
 *
 * @author cheng
 */
@Repository
public interface ServeDocMapper extends BaseMapper<ServeDoc> {

    List<ServiceDocVO> getDocList(@Param("dto") ServeDocPageDTO dto, @Param("endPageSize") Long endPageSize, @Param("startPageSize") Long startPageSize);

    Long getDocCount(@Param("dto") ServeDocPageDTO dto);
}
