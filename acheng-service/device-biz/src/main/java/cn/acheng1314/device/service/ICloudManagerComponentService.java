package cn.acheng1314.device.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerComponentQueryDTO;
import cn.acheng1314.device.dto.DeviceServicePageDTO;
import cn.acheng1314.device.entity.CloudManagerComponent;
import cn.acheng1314.device.vo.CloudManagerComponentServiceVO;
import cn.acheng1314.device.vo.CloudManagerComponentVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ICloudManagerComponentService extends IService<CloudManagerComponent> {

    ResponseWrap<List<CloudManagerComponentVO>> queryList(CloudManagerComponentQueryDTO dto);

    Page<CloudManagerComponentServiceVO> getDeviceServicePage(DeviceServicePageDTO dto);
}
