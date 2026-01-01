package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.device.dto.DeviceSystemInfoAddDTO;
import cn.acheng1314.device.dto.DeviceSystemInfoDTO;
import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceSystemInfo;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.mapper.DeviceSystemInfoMapper;
import cn.acheng1314.device.service.ICloudManagerDeviceMatchService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.service.IDeviceSystemInfoService;
import cn.acheng1314.device.service.IDeviceTypeService;
import cn.acheng1314.device.vo.DeviceSystemInfoQueryVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service("deviceSystemInfoService")
public class DeviceSystemInfoServiceImpl extends ServiceImpl<DeviceSystemInfoMapper, DeviceSystemInfo> implements IDeviceSystemInfoService {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Autowired
    private IDeviceSystemInfoService deviceSystemInfoService;

    @Autowired
    private ICloudManagerDeviceMatchService cloudManagerDeviceMatchService;

    @Override
    public void saveInfo(DeviceSystemInfoAddDTO dto) throws ValidFailedException {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        if (null == device) {
            throw new ValidFailedException("设备编号不存在");
        }

        DeviceSystemInfo deviceSystemInfo = new DeviceSystemInfo();
        BeanUtils.copyProperties(dto, deviceSystemInfo);

        DeviceSystemInfo deviceSystem = deviceSystemInfoService.getOne(Wrappers.<DeviceSystemInfo>lambdaQuery().eq(DeviceSystemInfo::getDeviceTag, dto.getDeviceTag()));
        if (null != deviceSystem) {
//            throw new ValidFailedException("该设备信息已添加");
            deviceSystemInfo.setId(deviceSystem.getId());
        }

        deviceSystemInfo.setDeviceTypeId(device.getDeviceTypeId());
        deviceSystemInfo.setDeviceId(device.getId());

        this.saveOrUpdate(deviceSystemInfo);
    }

    @Override
    public DeviceSystemInfoQueryVO getByDeviceTag(DeviceSystemInfoDTO dto) throws ValidFailedException {
        DeviceSystemInfo systemInfo = this.getOne(Wrappers.<DeviceSystemInfo>lambdaQuery().eq(DeviceSystemInfo::getDeviceTag, dto.getDeviceTag()));
        if (null == systemInfo) {
            throw new ValidFailedException("设备记录不存在");
        }
        CloudManagerDeviceMatch matchServiceOne = cloudManagerDeviceMatchService.getOne(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getDeviceTag, dto.getDeviceTag()));

        DeviceType type = deviceTypeService.getById(systemInfo.getDeviceTypeId());
        DeviceSystemInfoQueryVO deviceSystemInfoQueryVO = new DeviceSystemInfoQueryVO();
        BeanUtils.copyProperties(systemInfo, deviceSystemInfoQueryVO);
        if (matchServiceOne != null){
            deviceSystemInfoQueryVO.setDeviceName(matchServiceOne.getDeviceName());
        }
        deviceSystemInfoQueryVO.setDeviceTypeName(type.getName());
        return deviceSystemInfoQueryVO;
    }
}
