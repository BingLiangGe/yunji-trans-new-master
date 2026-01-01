package cn.acheng1314.user.mapper;

import cn.acheng1314.user.dto.CloudManagerUserPageDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CloudManagerUserMapper extends BaseMapper<CloudManagerUser> {

    List<CloudManagerUser> queryList(@Param("dto") CloudManagerUserPageDTO dto, @Param("endPageSize") Long endPageSize, @Param("startPageSize") Long startPageSize);

    Long queryListCount(@Param("dto") CloudManagerUserPageDTO dto);

}
