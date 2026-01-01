package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetCouponListDTO;
import cn.acheng1314.device.dto.PayInfoCancelDTO;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemotePayInfoApi;
import cn.acheng1314.device.utils.IpUtils;
import cn.acheng1314.device.vo.CouponInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/pay/info")
public class PayInfoController {

    @Autowired
    private RemotePayInfoApi remotePayInfoApi;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @PostMapping("/pay/payOrder")
    public ResponseWrap payOrder(@Validated @RequestBody PayOrderDTO dto, HttpServletRequest request){
        dto.setIp(IpUtils.getClientIp(request));
        return remotePayInfoApi.payOrder(dto);
    }

    @PostMapping("/cancel/order")
    public ResponseWrap<Void> cancelOrder(@RequestBody PayInfoCancelDTO dto){
        return remotePayInfoApi.cancelOrder(dto);
    }

    @PostMapping("/getCouponList")
    public ResponseWrap<List<CouponInfo>> getCouponList(@Validated @RequestBody GetCouponListDTO dto){
        return remoteDeviceApi.getCouponList(dto);
    }

    /**
     * 根据订单号查询订单接口
     */
    @GetMapping("/getOrderByOrderNo/{orderNo}")
    ResponseWrap getOrderByOrderNo(@PathVariable("orderNo") String orderNo){
        return remotePayInfoApi.getOrderByOrderNo(orderNo);
    }


}
