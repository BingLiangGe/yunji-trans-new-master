package cn.acheng1314.trans.components;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.aliyun.OSSClientFactory;
import cn.acheng1314.aliyun.enums.OSSBucketEnum;
import cn.acheng1314.device.dto.DoDeviceTypeDTO;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.ActiveDevice;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.feign.RemoteActiveDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.cache.OssEndpointUrlCache;
import cn.acheng1314.trans.dto.ws.v5.BaseControlDTO;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class DeviceOpenInitComponent {

    private final ConcurrentHashMap<String, Boolean> deviceInitStatus = new ConcurrentHashMap<>();

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteActiveDeviceApi remoteActiveDeviceApi;

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    @Autowired
    private OssEndpointUrlCache ossEndpointUrlCache;

    public boolean deviceCheck(Session session, String deviceTag) {
        deviceInitStatus.put(deviceTag, Boolean.FALSE);

        //设备激活状态
        ResponseWrap<ActiveDevice> device = remoteActiveDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build());
        if (HttpStatus.OK.value() != device.getCode()) {
            sendFailMsg(session, ResponseStatusEnum.INACTIVE);
            session.close();
            return false;
        }

        //设备类型
        ResponseWrap<DeviceType> typeResponseWrap = remoteDeviceTypeApi.getDeviceTypeByTag(new DoDeviceTypeDTO(device.getData().getDeviceTag()));
        if (HttpStatus.OK.value() != typeResponseWrap.getCode()) {
            sendFailMsg(session, ResponseStatusEnum.NOT_FOUND_DEVICE_TYPE);
            session.close();
            return false;
        }

        //设备
        ResponseWrap<Device> deviceTagResponse = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build());
        if (!Objects.equals(deviceTagResponse.getCode(), HttpStatus.OK.value())) {
            sendFailMsg(session, ResponseStatusEnum.NOT_FOUND_DEVICE);
            session.close();
            return false;
        }


        String ossUrl = ossEndpointUrlCache.getOssUrl(deviceTagResponse.getData().getRegionId().toString());

        //建立oss链接
        OSSClientFactory.createOss(OSSBucketEnum.YJ_SPEECH_HK, session.channel().id().asLongText(), ossUrl);
        session.setAttribute("isEncrypt", typeResponseWrap.getData().getIsEncrypt().toString());
        session.setAttribute("regionId", deviceTagResponse.getData().getRegionId().toString());

        return true;
    }

    public boolean getInitStatus(String deviceTag) {
        Boolean status = deviceInitStatus.get(deviceTag);
        //为空则初始化完毕
        if (null != status && status) {
            return true;
        }
        return false;
    }

    public void putInitStatus(String deviceTag, Boolean flag){
        deviceInitStatus.put(deviceTag, flag);
    }

    public void removeStatus(String deviceTag) {
        deviceInitStatus.remove(deviceTag);
    }

    private void sendFailMsg(Session session, ResponseStatusEnum statusEnum) {
        BaseControlDTO dto = new BaseControlDTO();
        dto.setCode(statusEnum.getCode());
        dto.setMsg(statusEnum.getMessage());
        session.sendText(JSONObject.toJSONString(dto));
    }

}
