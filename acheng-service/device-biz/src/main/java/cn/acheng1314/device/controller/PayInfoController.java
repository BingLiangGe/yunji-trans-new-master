package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.PayInfoCancelDTO;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.service.IPayInfoService;
import cn.acheng1314.device.vo.PayInfoCancelVO;
import cn.acheng1314.device.utils.IpUtils;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/pay")
@Api("支付相关接口")
public class PayInfoController {

    @Autowired
    private IPayInfoService payInfoService;

    @GetMapping("/info/{id}")
    public ResponseWrap<PayInfo> getInfoById(@PathVariable("id") Long id) {
        return ResponseWrap.<PayInfo>instance().wrap(payInfoService.getById(id), "查询成功");
    }

    /**
     * 支付订单
     *
     * @return
     */
    @PostMapping("/payOrder")
    public ResponseWrap payOrder(@Validated @RequestBody PayOrderDTO dto, HttpServletRequest request) {
        dto.setIp(IpUtils.getClientIp(request));
        return payInfoService.payOrder(dto);
    }

    /**
     * 支付订单
     *
     * @return
     */
    @PostMapping("/payOrderByIp")
    public ResponseWrap payOrderByIp(@Validated @RequestBody PayOrderDTO dto) {
        return payInfoService.payOrder(dto);
    }


    /**
     * 根据订单号查询订单接口
     */
    @GetMapping("/getOrderByOrderNo/{orderNo}")
    public ResponseWrap getOrderByOrderNo(@PathVariable("orderNo") String orderNo) {
        return payInfoService.getOrderByOrderNo(orderNo);
    }

    /**
     * 取消订单
     * @param dto
     * @return
     */
    @PostMapping("cancelOrder")
    public ResponseWrap<Void> cancelOrder(@RequestBody PayInfoCancelDTO dto){
        return payInfoService.cancelOrder(dto);
    }


    /**
     * 获取云币消费明细列表
     * @param dto
     * @return
     */
    @PostMapping("getConsumePage")
    public ResponseWrap<PageVo<PayInfoCancelVO>> getConsumePage(@RequestBody PayInfoCancelDTO dto){
        return payInfoService.getConsumePage(dto);
    }

    /**
     * 根据用户获取支付订单
     * @param userId
     * @return
     */
    @GetMapping("getPayInfoByUser/{userId}")
    public ResponseWrap<List<PayInfo>> getPayInfoByUser(@PathVariable("userId") String userId){
        return ResponseWrap.<PayInfo>instance().list(payInfoService.getListByUser(userId));
    }

}
