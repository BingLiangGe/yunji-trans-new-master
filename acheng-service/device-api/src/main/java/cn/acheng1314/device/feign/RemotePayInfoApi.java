package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.PayInfoCancelDTO;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.entity.PayInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * 支付相关接口
 */
@FeignClient(contextId = "remotePayInfoApi", value = "acheng-device")
public interface RemotePayInfoApi {
    /**
     * 支付订单
     *
     * @return
     */
    @PostMapping("/pay/payOrder")
    ResponseWrap payOrder(@Validated @RequestBody PayOrderDTO dto);

    /**
     * 根据订单号查询订单接口
     */
    @GetMapping("/pay/getOrderByOrderNo/{orderNo}")
    ResponseWrap getOrderByOrderNo(@PathVariable("orderNo") String orderNo);

    /**
     * 取消订单
     * @param dto
     * @return
     */
    @PostMapping("/pay/cancelOrder")
    ResponseWrap<Void> cancelOrder(@RequestBody PayInfoCancelDTO dto);

    @PostMapping("/pay/payOrderByIp")
    ResponseWrap payOrderByIp(@Validated @RequestBody PayOrderDTO dto);

    @GetMapping("/pay/getPayInfoByUser/{userId}")
    ResponseWrap<List<PayInfo>> getPayInfoByUser(@PathVariable("userId") String userId);
}
