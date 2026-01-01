package cn.acheng1314.device.mapper;

import cn.acheng1314.device.entity.DeviceCloudFile;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeviceCloudFileMapper extends BaseMapper<DeviceCloudFile> {

    void saveByVersion(@Param("list")List<DeviceCloudFile> list);
}
