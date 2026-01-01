package cn.acheng1314.device.pay;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.dto.pay.MealParam;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DevicePushMsg;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.service.IDevicePushMsgService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.service.IPayInfoService;
import cn.acheng1314.trans.dto.TransVipPayRecordAddDTO;
import cn.acheng1314.trans.entity.TransVipLevel;
import cn.acheng1314.trans.feign.RemoteTransVipLevelApi;
import cn.acheng1314.trans.feign.RemoteTransVipPayRecordApi;
import cn.acheng1314.trans.feign.RemoteVipUserInfoApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import javax.validation.ValidationException;
import java.sql.Wrapper;

@Component
public class VipPayComponent implements BusinessPayTypeService {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RemoteTransVipLevelApi remoteTransVipLevelApi;

    @Autowired
    private RemoteTransVipPayRecordApi remoteTransVipPayRecordApi;

    @Autowired
    private RemoteVipUserInfoApi remoteVipUserInfoApi;

    @Autowired
    private IPayInfoService payInfoService;

    @Autowired
    private IDevicePushMsgService devicePushMsgService;

    @Override
    public void saveOrder(PayInfo payInfo, PayOrderDTO dto, MealParam param) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        if (null == device) {
            throw new BusinessException("设备号不存在");
        }


        TransVipLevel transVipLevel = remoteTransVipLevelApi.list().getData().get(0);

        //保存支付记录
        TransVipPayRecordAddDTO transVipPayRecord = new TransVipPayRecordAddDTO();
        transVipPayRecord.setPayOrderId(payInfo.getId());
        transVipPayRecord.setDeviceTag(payInfo.getDeviceTag());
        transVipPayRecord.setRegionId(device.getRegionId());
        transVipPayRecord.setDeviceTypeId(device.getDeviceTypeId());
        transVipPayRecord.setVipId(transVipLevel.getId());
        transVipPayRecord.setPayAmt(payInfo.getPayAmt());
        transVipPayRecord.setOriginalAmt(payInfo.getOriginalAmt());
        transVipPayRecord.setPayType(payInfo.getPayType());
        transVipPayRecord.setStatus(payInfo.getPayStatus());
        transVipPayRecord.setActivityIds(JSONObject.toJSONString(dto.getCouponIdList()));
        remoteTransVipPayRecordApi.save(transVipPayRecord);
    }

    @Override
    public void saveSuccessOrder(PayInfo payInfo) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, payInfo.getDeviceTag()));
        if (null == device) {
            throw new BusinessException("设备号不存在");
        }

        payInfoService.saveOrUpdate(payInfo);

        ResponseWrap<Void> responseWrap = remoteVipUserInfoApi.openVip(payInfo);
        if (!responseWrap.getCode().equals(HttpStatus.OK.value())) {
            throw new ValidationException(responseWrap.getMsg());
        }

        //消息推送
        DevicePushMsg devicePushMsg = new DevicePushMsg();
        devicePushMsg.setDeviceTag(payInfo.getDeviceTag());
        devicePushMsg.setRegionId(device.getRegionId());
//        devicePushMsg.setImgUrl();
        devicePushMsg.setDeviceTypeId(device.getDeviceTypeId());
        devicePushMsg.setTitle("VIP开通成功!");
        devicePushMsg.setText(String.format("您的设备%s开通了VIP会员服务!", device.getTag()));
        devicePushMsgService.save(devicePushMsg);

    }
}
