package cn.acheng1314.device.mapper;

import cn.acheng1314.device.entity.AppLogDeviceTag;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.springframework.stereotype.Repository;

/**
 * app灰度更新记录关联比表
 */
@Repository
public interface AppLogDeviceTagMapper extends BaseMapper<AppLogDeviceTag> {
}
