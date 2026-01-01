package cn.acheng1314.user.mapper;

import cn.acheng1314.user.entity.CloudManagerFeedback;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface CloudManagerFeedbackMapper extends BaseMapper<CloudManagerFeedback> {

    List<CloudManagerFeedback> queryList(@Param("deviceTag") String deviceTag, @Param("deviceType") Integer deviceType, @Param("status") String status,
                                         @Param("type") Integer type, @Param("endPageSize") Long endPageSize, @Param("startPageSize") Long startPageSize,
                                         @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);

    Long queryListCount(@Param("deviceTag") String deviceTag, @Param("deviceType") Integer deviceType, @Param("status") String status,
                        @Param("type") Integer type, @Param("startDateTime") LocalDateTime startDateTime, @Param("endDateTime") LocalDateTime endDateTime);
}
