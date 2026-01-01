package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.DeviceType;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * 设备类型服务
 *
 * @author cheng
 */
public interface IDeviceTypeService extends IService<DeviceType> {

    /**
     * 获取设备类型的分页信息
     *
     * @param dto
     * @return
     */
    ResponseWrap<PageVo<DeviceType>> getListByPage(DeviceTypeListDTO dto);

    /**
     * 添加设备类型
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> add(DeviceTypeDTO dto);

    ResponseWrap<Boolean> updateDeviceType(DeviceTypeDTO dto);

    /**
     * 删除设备类型
     *
     * @param dto
     * @return
     */
    ResponseWrap<Boolean> delDeviceType(DelDeviceTypeDTO dto);

    /**
     * 根据设备tag查询设备类型
     *
     * @param dto
     * @return
     */
    ResponseWrap<DeviceType> getDeviceTypeByTag(DoDeviceTypeDTO dto);

    /**
     * 根据类型id查询所有类型数据
     *
     * @param dto
     * @return
     */
    ResponseWrap<List<DeviceType>> getDeviceTypeByTypeIds(GetDeviceTypeDTO dto);
}
