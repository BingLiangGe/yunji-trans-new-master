package cn.acheng1314.device.service;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.vo.*;
import cn.acheng1314.region.vo.ProviderVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 设备服务
 *
 * @author cheng
 */
public interface IDeviceService extends IService<Device> {

    /**
     * 保存设备。支持新建和修改
     *
     * @param dto
     * @return
     */
    Boolean putDevice(DeviceDTO dto) throws Exception;

    Boolean add(DeviceDTO dto) throws Exception;

    Boolean updateDevice(UpdateDeviceDTO dto) throws Exception;

    /**
     * 根据渠道id查询设备，支持批量查询，此处必须加索引
     *
     * @param dto
     * @return
     */
    List<Device> getDeviceByRegion(GetDeviceByRegionDTO dto);

    List<Device> getDeviceByDeviceType(List<Integer> typeIds);

    ResponseWrap<PageVo<DeviceVO>> devicePage(DevicePageDTO dto);

    /**
     * 删除设备
     *
     * @param dto
     * @return
     */
    Boolean delDevice(DelDeviceDTO dto) throws ValidFailedException;

    ResponseWrap<Boolean> changeRegionByTag(ActiveDeviceRegionDTO dto);

    ResponseWrap<Boolean> changeRegionById(DeviceRegionDTO dto);

    ResponseWrap<ProviderVO> getServiceProvider(InitDeviceDTO dto);

    /**
     * 批量导入数据
     *
     * @return
     */
    ResponseWrap<Void> addBatch(AddBatchDeviceDTO dto);

    ResponseWrap<List<Device>> getDeviceByTags(GetDeviceByTagsDTO dto);

    List<Device> matchDeviceByTag(String deviceTag);

    ResponseWrap<List<Device>> getDeviceByRegionIdAndType(List<Integer> deviceTypeIds, Integer regionId);

    ResponseWrap<DeviceResourceVO> getDeviceResourceByTag(String deviceTag);

    List<CouponInfo> getCouponList(GetCouponListDTO dto);

    PageVo<DeviceUserWalletVO> getDeviceUserWallet(DeviceUserWalletPageDTO dto);

    PageVo<DeviceActivityVO> getDeviceActivityList(DeviceUserWalletPageDTO dto);

    void qaAddDevice(DeviceAddQaDTO dto);

    DeviceDetailDTO getDeviceByTag(String deviceTag);
}
