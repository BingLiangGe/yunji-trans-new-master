package cn.acheng1314.device.mapper;

import cn.acheng1314.device.dto.PayInfoCancelDTO;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.vo.PayInfoCancelVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * @Title: 支付记录
 * @Author: X-TAN
 * @Date: 2020/6/18 15:11
 */
@Repository
public interface PayInfoMapper extends BaseMapper<PayInfo> {

    List<PayInfoCancelVO> queryList(@Param("dto") PayInfoCancelDTO dto, @Param("endPageSize") Long endPageSize, @Param("startPageSize") Long startPageSize);

    Long queryListCount(@Param("dto") PayInfoCancelDTO dto);
}
