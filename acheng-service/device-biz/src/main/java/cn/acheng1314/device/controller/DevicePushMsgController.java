package cn.acheng1314.device.controller;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DevicePushMsgPageDTO;
import cn.acheng1314.device.dto.DevicePushMsgUpdateDTO;
import cn.acheng1314.device.entity.CloudManagerDeviceMatch;
import cn.acheng1314.device.entity.DevicePushMsg;
import cn.acheng1314.device.service.ICloudManagerDeviceMatchService;
import cn.acheng1314.device.service.IDevicePushMsgService;
import cn.acheng1314.device.vo.DevicePushMsgVO;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RequestMapping("device/push/msg")
@RestController
public class DevicePushMsgController {

    @Autowired
    private IDevicePushMsgService devicePushMsgService;

    @Autowired
    private ICloudManagerDeviceMatchService cloudManagerDeviceMatchService;

    @PostMapping("/getMsg")
    public ResponseWrap<PageVo<DevicePushMsgVO>> getMsg(@RequestBody DevicePushMsgPageDTO dto) {
        List<CloudManagerDeviceMatch> list = cloudManagerDeviceMatchService.list(Wrappers.<CloudManagerDeviceMatch>lambdaQuery().eq(CloudManagerDeviceMatch::getManagerUserId, dto.getUserId()));

        if (CollectionUtils.isEmpty(list)) {
            throw new BusinessException("当前账号下无绑定设备");
        }

        List<String> deviceTags = list.stream().map(CloudManagerDeviceMatch::getDeviceTag).collect(Collectors.toList());

        return ResponseWrap.<DevicePushMsgVO>instance().coverToPage(devicePushMsgService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DevicePushMsg>lambdaQuery().in(DevicePushMsg::getDeviceTag, deviceTags)).convert(item -> {
                    DevicePushMsgVO vo = new DevicePushMsgVO();
                    vo.setImgUrl(item.getImgUrl());
                    vo.setId(item.getId());
                    vo.setCreateTime(item.getCreateTime());
                    vo.setStatus(item.getStatus());
                    vo.setText(item.getText());
                    vo.setTitle(item.getTitle());
                    return vo;
                }
        ));
    }

    @PostMapping("/updateStatus")
    public ResponseWrap<Void> updateStatus(@RequestBody DevicePushMsgUpdateDTO dto){
        devicePushMsgService.update(Wrappers.<DevicePushMsg>lambdaUpdate().in(DevicePushMsg::getId, dto.getId()).set(DevicePushMsg::getStatus, 1));
        return ResponseWrap.<Void>instance().ok();
    }
}
