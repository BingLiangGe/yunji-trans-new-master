package cn.acheng1314.device.mapper;

import cn.acheng1314.device.dto.DeviceServicePageDTO;
import cn.acheng1314.device.dto.DeviceUserWalletPageDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.vo.DeviceActivityVO;
import cn.acheng1314.device.vo.DeviceUserWalletVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 设备基础操作映射
 *
 * @author cheng
 */
@Repository
public interface DeviceMapper extends BaseMapper<Device> {

    /**
     * 获取设备对用用户账号页
     * @param dto
     * @param endPageSize
     * @param startPageSize
     * @return
     */
    List<DeviceUserWalletVO> queryList(@Param("dto") DeviceUserWalletPageDTO dto, @Param("endPageSize") Long endPageSize, @Param("startPageSize")Long startPageSize);

    /**
     * 获取设备对用用户账号数量
     * @param dto
     * @return
     */
    Long queryListCount(@Param("dto") DeviceUserWalletPageDTO dto);

    /**
     * 获取设备对于vip页
     * @param dto
     * @param endPageSize
     * @param startPageSize
     * @return
     */
    List<DeviceActivityVO> getDeviceActivityList(@Param("dto") DeviceUserWalletPageDTO dto, @Param("endPageSize") Long endPageSize, @Param("startPageSize") Long startPageSize);

    /**
     * 获取设备对于vip页
     * @param dto
     * @return
     */
    Long getDeviceActivityCount(@Param("dto") DeviceUserWalletPageDTO dto);

}
