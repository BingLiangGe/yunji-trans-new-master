package cn.acheng1314.device.mapper;

import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface CloudManagerDeviceMatchMapper extends BaseMapper<CloudManagerDeviceMatch> {

    @Select("select manager_user_id from t_cloud_manager_device_match where device_tag = #{build.deviceTag}")
    String getUserId(@Param("build") CloudManagerDeviceMatch build);

}
