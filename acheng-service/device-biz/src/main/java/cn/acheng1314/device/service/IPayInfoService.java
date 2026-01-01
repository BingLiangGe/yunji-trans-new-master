package cn.acheng1314.device.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.PayInfoCancelDTO;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.vo.BuyInfoVO;
import cn.acheng1314.device.vo.PayInfoCancelVO;
import com.baomidou.mybatisplus.extension.service.IService;

import javax.servlet.http.HttpServletRequest;
import java.util.List;

/**
 * @Title: 支付记录
 * @Author: X-TAN
 * @Date: 2020/6/18 15:11
 */
public interface IPayInfoService extends IService<PayInfo> {

    ResponseWrap payOrder(PayOrderDTO dto);

    PayInfo queryOrderByTradeNo(String outTradeNo);

//    void paySuccessAndUpdateVoiceBalance(PayInfo payInfo, String deviceTag, Integer regionId);

//    void paySuccessAndUpdateSkydriveBalance(PayInfo payInfo, String deviceTag, String skydriveType, Integer regionId);

    void payFailAndUpdateCouponInfo(PayInfo payInfo, String deviceTag, String couponIds,String couponType);

    ResponseWrap getOrderByOrderNo(String orderNo);

    BuyInfoVO queryBuyInfo(Long payOrderId, String deviceResource);

    ResponseWrap<Void> cancelOrder(PayInfoCancelDTO dto);

    ResponseWrap<PageVo<PayInfoCancelVO>> getConsumePage(PayInfoCancelDTO dto);

    List<PayInfo> getListByUser(String userId);
}
