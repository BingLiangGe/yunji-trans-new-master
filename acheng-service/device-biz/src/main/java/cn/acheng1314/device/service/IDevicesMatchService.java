package cn.acheng1314.device.service;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.BianJianDeviceResourceDTO;
import cn.acheng1314.device.entity.DeviceMatch;
import cn.acheng1314.device.vo.DeviceMatchVO;
import cn.acheng1314.device.vo.ImResponse;
import cn.acheng1314.device.vo.ImResponseInfo;
import cn.acheng1314.multimedia.model.DeviceResource;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IDevicesMatchService extends IService<DeviceMatch> {

    //跟据设备号获取配对码
    String getMatchPairCode(String deviceId) throws ValidFailedException;

    //配对返回已配对的设备ID
    String matchPair(String deviceId, String localCode, String pairCode) throws ValidFailedException;

    boolean confirmPair(String deviceId, String localCode, String pairDeviceId, String pairCode) throws Exception;

    //交换设备角色
    boolean deviceRoleSwap(String masterDevice, String slaveDevice);

    //取获本机器配对的设备
    ImResponseInfo getMatchPairDevice(String deviceId) throws ValidFailedException;
    //根据投屏码获取配对的设备信息
    DeviceMatchVO getMatchDeviceByScreenCode(String screenCode);

    ImResponse.Info getImInfo(String deviceId) throws ValidFailedException;

    //解除绑定
    boolean unBindingPair(String deviceId) throws ValidFailedException;

    /**
     * 刷新当前设备投屏内容
     * @param deviceId
     * @return
     */
    boolean refreshScreenContent(String deviceId);

    //根据设备号和文件类型获取文件
    ResponseWrap<List<DeviceResource>> getResourceList(BianJianDeviceResourceDTO dto);

    /**
     * 重新初始化im
     *
     * @param deviceId
     * @return
     */
    ImResponse.Info refreshImInfo(String deviceId) throws ValidFailedException;

    /**
     * 获取配对信息
     * @param deviceId
     * @return
     */
    DeviceMatchVO getMatchDeviceByDeviceId(String deviceId);
}
