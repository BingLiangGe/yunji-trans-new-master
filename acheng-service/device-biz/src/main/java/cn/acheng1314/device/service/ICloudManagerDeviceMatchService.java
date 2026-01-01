package cn.acheng1314.device.service;

import acheng1314.cn.exceptions.ValidFailedException;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchDTO;
import cn.acheng1314.device.dto.CloudManagerDeviceMatchUpdateDTO;
import cn.acheng1314.device.dto.CloudManagerDeviceQueryDTO;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import cn.acheng1314.device.vo.CloudManagerDeviceVO;
import cn.acheng1314.device.vo.DeviceListByRegionVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ICloudManagerDeviceMatchService extends IService<CloudManagerDeviceMatch> {

    CloudManagerDeviceVO matchUser(CloudManagerDeviceMatchDTO dto);

    boolean cancelMatchUser(CloudManagerDeviceMatchDTO dto) throws ValidFailedException;

    void changeDefault(CloudManagerDeviceMatchDTO dto);

    List<CloudManagerDeviceVO> queryList(CloudManagerDeviceQueryDTO dto);

    CloudManagerMatchUserDTO getUserByDeviceTag(String deviceTag) throws ValidFailedException;

    void updateByUserAccount(CloudManagerDeviceMatchUpdateDTO dto);

    List<DeviceListByRegionVO> queryListByRegion(String userId);
}
