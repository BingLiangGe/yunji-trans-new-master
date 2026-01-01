package cn.acheng1314.device.mapper;

import cn.acheng1314.device.dto.ActiveDevicePageDTO;
import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.vo.ActiveDeviceVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

/**
 * 用户设备、已激活设备相关操作
 *
 * @author cheng
 */
@Repository
public interface ActiveDeviceMapper extends BaseMapper<ActiveDevice> {

    /**
     * 查询分页
     *
     * @param dto
     * @return
     */
    IPage<ActiveDeviceVO> selectActiveDevicePage(Page page, @Param("dto") ActiveDevicePageDTO dto);
}
