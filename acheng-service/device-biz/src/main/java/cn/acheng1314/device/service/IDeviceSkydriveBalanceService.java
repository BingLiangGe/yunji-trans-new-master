package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.GetSkyDriveBalanceDTO;
import cn.acheng1314.device.dto.skydrive.ReduceSkydriveBalanceDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveBalancePageDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.vo.DeviceSkydriveBalanceVo;
import com.baomidou.mybatisplus.extension.service.IService;
import lombok.SneakyThrows;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface IDeviceSkydriveBalanceService extends IService<DeviceSkydriveBalance> {

    /**
     * 添加网盘容量
     *
     * @param deviceTag 设备标识
     * @param size      容量大小（kb）
     * @param regionId  渠道
     * @param type      网盘类型
     */
    ResponseWrap<DeviceSkydriveBalance> addBalance(String deviceTag, BigDecimal size, Integer regionId, String type, Integer timeLength);

    /**
     * 减少网盘容量
     */
    @SneakyThrows
    ResponseWrap<DeviceSkydriveBalance> reduceBalance(ReduceSkydriveBalanceDTO dto);

    ResponseWrap<PageVo<DeviceSkydriveBalanceVo>> findPage(SkydriveBalancePageDTO dto);

    ResponseWrap<DeviceSkydriveBalance> queryByTagAndChannel(GetSkyDriveBalanceDTO dto);

    ResponseWrap<List<DeviceSkydriveBalance>> queryBalancesByTag(String deviceTag);

    void addBalanceByDeviceActive(Device device);

    List<DeviceSkydriveBalance> queryBalancesByTime(LocalDateTime localDateTime);
}
