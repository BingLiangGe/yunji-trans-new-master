package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddBatchCouponRelDTO;
import cn.acheng1314.device.service.IDeviceCouponRelService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 设备优惠劵控制器
 */
@RestController
@RequestMapping("/device/coupon")
public class DeviceCouponRelController {

    @Autowired
    private IDeviceCouponRelService deviceCouponRelService;

    /**
     * 批量添加设备优惠劵
     *
     * @return
     */
    @PostMapping("/addBatch")
    public ResponseWrap<Void> addBatch(@Validated @RequestBody AddBatchCouponRelDTO dto) {
        if (CollectionUtils.isEmpty(dto.getModelList())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "优惠劵信息不能为空！");
        }
        return deviceCouponRelService.addBatchRel(dto.getModelList());
    }


}
