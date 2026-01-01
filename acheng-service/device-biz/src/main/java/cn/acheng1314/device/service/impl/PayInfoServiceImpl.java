package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.ForbiddenException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.PayInfoCancelDTO;
import cn.acheng1314.device.dto.pay.MQPayDTO;
import cn.acheng1314.device.dto.pay.MealParam;
import cn.acheng1314.device.dto.pay.PayOrderDTO;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.mapper.CloudManagerDeviceMatchMapper;
import cn.acheng1314.device.mapper.PayInfoMapper;
import cn.acheng1314.device.pay.BusinessPayTypeFactory;
import cn.acheng1314.device.pay.BusinessPayTypeService;
import cn.acheng1314.device.service.*;
import cn.acheng1314.device.utils.IpUtils;
import cn.acheng1314.device.utils.UuidUtils;
import cn.acheng1314.device.vo.BuyInfoVO;
import cn.acheng1314.device.vo.PayInfoCancelVO;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.constant.DiscountTypeEnum;
import cn.acheng1314.operator.dto.CouponIdsAndTypeDTO;
import cn.acheng1314.operator.dto.PayCoinMealQueryDTO;
import cn.acheng1314.operator.entity.PayCoinMeal;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.feign.RemoteActivityApi;
import cn.acheng1314.operator.feign.RemotePayCoinApi;
import cn.acheng1314.operator.feign.RemoteSkydriveMealApi;
import cn.acheng1314.operator.feign.RemoteVoiceMealApi;
import cn.acheng1314.operator.utils.CalcAmountUtils;
import cn.acheng1314.operator.vo.CoinMealVO;
import cn.acheng1314.operator.vo.CouponDetailVO;
import cn.acheng1314.pay.constant.PayChannelEnum;
import cn.acheng1314.pay.model.PayOrderModel;
import cn.acheng1314.pay.service.IPayService;
import cn.acheng1314.pay.service.PayFactory;
import cn.acheng1314.rabbitmq.constants.QueueConstants;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.trans.dto.WSBindingQueryDTO;
import cn.acheng1314.trans.dto.ws.BaseModel;
import cn.acheng1314.trans.entity.TransVipPayRecord;
import cn.acheng1314.trans.entity.WebSocketBinding;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.feign.RemoteTransVipPayRecordApi;
import cn.acheng1314.trans.feign.RemoteTransVipPriceApi;
import cn.acheng1314.trans.feign.RemoteWSBindingApi;
import cn.acheng1314.trans.vo.TransVipPriceVO;
import cn.acheng1314.user.entity.UserWalletRecord;
import cn.acheng1314.user.feign.RemoteUserWalletInfoApi;
import cn.acheng1314.user.feign.RemoteUserWalletRecordApi;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;

import javax.servlet.http.HttpServletRequest;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Title: 支付记录
 * @Author: X-TAN
 * @Date: 2020/6/18 15:11
 */
@Slf4j
@Service
@Transactional(rollbackFor = Exception.class)
public class PayInfoServiceImpl extends ServiceImpl<PayInfoMapper, PayInfo> implements IPayInfoService {

    @Autowired
    private RemoteSkydriveMealApi remoteSkydriveMealApi;
    @Autowired
    private RemoteVoiceMealApi remoteVoiceMealApi;
    @Autowired
    private RemoteActivityApi remoteActivityApi;

    @Autowired
    private IVoiceBuyInfoService voiceBuyInfoService;

    @Autowired
    private ISkydriveBuyInfoService skydriveBuyInfoService;

    @Autowired
    private IDeviceCouponRelService deviceCouponRelService;

    @Autowired
    private PayFactory payFactory;

    @Autowired
    private IDeviceVoiceBalanceService deviceVoiceBalanceService;

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private RemoteWSBindingApi remoteWSBindingApi;

    @Autowired
    private BusinessPayTypeFactory businessPayTypeFactory;

    @Autowired
    private RemoteTransVipPriceApi remoteTransVipPriceApi;

    @Autowired
    private RemotePayCoinApi remotePayCoinApi;

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private CloudManagerDeviceMatchMapper cloudManagerDeviceMatchMapper;

    @Autowired
    private RemoteUserWalletInfoApi remoteUserWalletInfoApi;

    @Autowired
    private RemoteTransVipPayRecordApi remoteTransVipPayRecordApi;

    @Autowired
    private ICloudManagerDeviceMatchService cloudManagerDeviceMatchService;

    @Autowired
    private RemoteUserWalletRecordApi remoteUserWalletRecordApi;

    /**
     * 支付订单
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap payOrder(PayOrderDTO dto) {
        PayInfo payInfo = new PayInfo();
        try {
            //校验套餐id
            DeviceResourcesEnum deviceResourcesEnum = DeviceResourcesEnum.checkCode(dto.getResourceType());
            if (null == deviceResourcesEnum) {
                return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "资源类型输入有误！");
            }
            BusinessPayTypeService payTypeService = businessPayTypeFactory.route(deviceResourcesEnum);
            String payChannelStr = dto.getPayChannel();
            String[] split = payChannelStr.split("-");
            String payChannel = split[0];
            String pay = split[1];
            PayChannelEnum payChannelEnum = PayChannelEnum.getEnumByCode(payChannel);
            if (null == payChannelEnum) {
                return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "支付方式有误！");
            }
            MealParam param = new MealParam();
            param.setResourceType(dto.getResourceType());
            //校验套餐信息
            ResponseWrap responseWrap = this.checkMeal(dto, param, deviceResourcesEnum, payInfo);
            if (null != responseWrap) {
                return responseWrap;
            }
            //校验优惠劵信息
            responseWrap = this.checkCoupon(dto, param);
            if (null != responseWrap) {
                return responseWrap;
            }

            CloudManagerMatchUserDTO userDTO = cloudManagerDeviceMatchService.getUserByDeviceTag(dto.getDeviceTag());
            if (null == userDTO) {
                return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "该设备未绑定用户");
            }

            dto.setPayChannel(payChannel);
            IPayService payServiceRoute = payFactory.getPayServiceRoute(payChannelEnum);
            //保存订单数据
            payInfo.setUserId(userDTO.getUserId());
            payInfo.setDeviceTag(dto.getDeviceTag());
            payInfo.setOrderNo(UuidUtils.getUUID());
            payInfo.setPayAmt(param.getPayAmt());
            payInfo.setOriginalAmt(param.getOriginalPrice());
            payInfo.setPayType(param.getResourceType());
            payInfo.setPayStatus(PayStatusEnum.PAY_ING.getCode());
            payInfo.setPayTime(LocalDateTime.now());
            payInfo.setPayChannel(dto.getPayChannel());
            payInfo.setMealId(dto.getMealId().intValue());
            switch (deviceResourcesEnum) {
                case YUN_COIN:
                    payInfo.setMealDetail(param.getCoinNum().toString());
                    break;
                case VIP:
                    payInfo.setMealDetail(param.getVipTimes().toString());
                    break;
            }
//            payInfo.setTimeLength(param.getTimeLength());
//            payInfo.setMealSize(param.getSize());

            JSONObject result = new JSONObject();
            result.put("outTradeNo", payInfo.getOrderNo());
            if (param.getPayAmt().compareTo(BigDecimal.ZERO) == 0) {

                payInfo.setPayStatus(PayStatusEnum.PAY_SUCCESS.getCode());
                payTypeService.saveSuccessOrder(payInfo);

//                if (DeviceResourcesEnum.VOICE.getCode().equals(deviceResourcesEnum.getCode())) {
//                    //更新支付状态，更改余额数据，
//                    this.paySuccessAndUpdateVoiceBalance(payInfo, dto.getDeviceTag(),
//                            param.getRegionId());
//                } else {
//                    log.info("网盘");
//                    //更新支付状态，更改余额数据，
//                    this.paySuccessAndUpdateSkydriveBalance(payInfo, dto.getDeviceTag(),
//                            deviceResourcesEnum.getCode(), param.getRegionId());
//                }
            } else {
                PayOrderModel payOrderModel = new PayOrderModel();
                payOrderModel.setOutTradeNo(payInfo.getOrderNo());
                payOrderModel.setIp(dto.getIp());
                payOrderModel.setTradeAmt(param.getPayAmt().multiply(new BigDecimal("100")));
                payOrderModel.setBody(DeviceResourcesEnum.checkCode(dto.getResourceType()).getCode());
                if ("SCAN".equals(pay)) {
                    result = payServiceRoute.scanCodePay(payOrderModel);
                } else {
                    result = payServiceRoute.appPay(payOrderModel);
                }
                this.save(payInfo);
                payTypeService.saveOrder(payInfo, dto, param);
            }
            //保存订单时加上优惠券信息
            this.addBuyInfo(dto, param, payInfo.getId(), deviceResourcesEnum);
            return ResponseWrap.instance().ok(result, "下单成功！");
        } catch (Exception e) {
            log.error("支付订单异常:", e);
            if (null != payInfo.getId()) {
                payInfo.setPayStatus(PayStatusEnum.PAY_FAIL.getCode());
                this.payFailAndUpdateCouponInfo(payInfo, dto.getDeviceTag(), CollectionUtils.isEmpty(dto.getCouponIdList()) ? null : dto.getCouponIdList().toString(), dto.getResourceType());
            }
            throw e;
        }
    }

    @Override
    public PayInfo queryOrderByTradeNo(String outTradeNo) {
        return this.getOne(Wrappers.<PayInfo>lambdaQuery().eq(PayInfo::getOrderNo, outTradeNo));
    }

//    /**
//     * 支付成功并更新语音余额表数据
//     *
//     * @param payInfo
//     * @param regionId
//     */
//    @SneakyThrows
//    @Override
//    public void paySuccessAndUpdateVoiceBalance(PayInfo payInfo, String deviceTag, Integer regionId) {
//        this.saveOrUpdate(payInfo);
//        //修改余额表信息
//        BigDecimal mealSize = new BigDecimal(payInfo.getMealSize()).multiply(new BigDecimal(60));
//        ResponseWrap<DeviceVoiceBalance> responseWrap = deviceVoiceBalanceService.addBalance(deviceTag, mealSize, regionId,
//                payInfo.getTimeLength(), Boolean.FALSE);
//        if (HttpStatus.OK.value() != responseWrap.getCode()) {
//            log.info("修改语音余额表信息失败：{}", responseWrap);
//            throw new ForbiddenException("修改余额表信息失败");
//        }
//        coverMQPayMessage(deviceTag, payInfo.getOrderNo(), payInfo.getPayStatus().toString(), null);
//    }

//    /**
//     * 支付成功并更新网盘余额表数据
//     *
//     * @param payInfo
//     * @param regionId
//     */
//    @SneakyThrows
//    @Override
//    public void paySuccessAndUpdateSkydriveBalance(PayInfo payInfo, String deviceTag, String skydriveType, Integer regionId) {
//        this.saveOrUpdate(payInfo);
//        //修改余额表信息
//        BigDecimal bigDecimal = new BigDecimal(1024);
//        BigDecimal mealSizeKb = new BigDecimal(payInfo.getMealSize()).multiply(bigDecimal).multiply(bigDecimal);
//        ResponseWrap<DeviceSkydriveBalance> responseWrap = deviceSkydriveBalanceService.addBalance(deviceTag, mealSizeKb,
//                regionId, skydriveType, payInfo.getTimeLength());
//        if (HttpStatus.OK.value() != responseWrap.getCode()) {
//            log.info("修改网盘余额表信息失败：{}", responseWrap);
//            throw new ForbiddenException("修改余额表信息失败");
//        }
//
//        coverMQPayMessage(deviceTag, payInfo.getOrderNo(), payInfo.getPayStatus().toString(), null);
//    }

    /**
     * 支付失败，并修改优惠劵使用状态
     *
     * @param payInfo
     * @param couponIds
     */
    @SneakyThrows
    @Override
    public void payFailAndUpdateCouponInfo(PayInfo payInfo, String deviceTag, String couponIds, String couponType) {
        this.saveOrUpdate(payInfo);
        if (StringUtils.isNotBlank(couponIds)) {
            List couponIdList = JSONArray.parseObject(couponIds, List.class);
            List<Long> couponIdLongList = new ArrayList<>();
            for (Object couponId : couponIdList) {
                couponIdLongList.add(Long.valueOf(couponId.toString()));
            }
            deviceCouponRelService.updateRelUsedByIds(couponIdLongList, deviceTag, Boolean.FALSE, null, couponType);
        }

        coverMQPayMessage(deviceTag, payInfo.getOrderNo(), payInfo.getPayStatus().toString(), null);

    }

    /**
     * 根据订单号查询订单接口
     *
     * @param orderNo
     * @return
     */
    @Override
    public ResponseWrap<PayInfo> getOrderByOrderNo(String orderNo) {
        PayInfo info = this.getOne(Wrappers.<PayInfo>lambdaQuery().eq(PayInfo::getOrderNo, orderNo));
        if (null == info) {
            return ResponseWrap.<PayInfo>instance().initHttpCode(HttpStatus.NOT_FOUND, "订单信息不存在");
        }
        return ResponseWrap.<PayInfo>instance().ok(info, "查询成功！");
    }

    /**
     * 查询购买信息
     *
     * @param payOrderId
     * @param deviceResource
     * @return
     */
    @Override
    public BuyInfoVO queryBuyInfo(Long payOrderId, String deviceResource) {
        BuyInfoVO vo = null;
        switch (DeviceResourcesEnum.checkCode(deviceResource)) {
            case VIP:
                TransVipPayRecord vipPayRecord = remoteTransVipPayRecordApi.getByOrderId(payOrderId.toString()).getData();
                vo = new BuyInfoVO();
                vo.setCouponIds(null);
                vo.setDeviceTag(vipPayRecord.getDeviceTag());
                vo.setRegionId(vipPayRecord.getRegionId());
                vo.setPayOrderId(vipPayRecord.getPayOrderId());
                break;
            case YUN_COIN:
                UserWalletRecord record = remoteUserWalletRecordApi.getRecord(payOrderId.toString()).getData();
                vo = new BuyInfoVO();
                vo.setCouponIds(null);
                vo.setPayOrderId(record.getOrderId());
                vo.setRegionId(record.getRegionId());
                vo.setDeviceTag(record.getDeviceTag());
                break;
            case LOCAL:
                log.info("网盘");
                SkydriveBuyInfo skydriveBuyInfo = skydriveBuyInfoService.queryBuyInfoByPayOrderId(payOrderId);
                if (null == skydriveBuyInfo) {
                    log.info("网盘购买记录不存在");
                    return null;
                }
                vo = new BuyInfoVO();
                vo.setCouponIds(skydriveBuyInfo.getActivityIds());
                vo.setDeviceTag(skydriveBuyInfo.getDeviceTag());
                vo.setRegionId(skydriveBuyInfo.getRegionId());
                vo.setPayChannel(skydriveBuyInfo.getPayChannel());
                vo.setPayOrderId(skydriveBuyInfo.getPayOrderId());
                break;
            case VOICE:
                log.info("语音包");
                VoiceBuyInfo voiceBuyInfo = voiceBuyInfoService.queryBuyInfoByPayOrderId(payOrderId);
                if (null == voiceBuyInfo) {
                    log.info("语音包购买记录不存在");
                    return null;
                }
                vo = new BuyInfoVO();
                vo.setCouponIds(voiceBuyInfo.getActivityIds());
                vo.setDeviceTag(voiceBuyInfo.getDeviceTag());
                vo.setRegionId(voiceBuyInfo.getRegionId());
                vo.setPayChannel(voiceBuyInfo.getPayChannel());
                vo.setPayOrderId(voiceBuyInfo.getPayOrderId());
                break;
        }
        return vo;
    }

    @Transactional
    public ResponseWrap<Void> cancelOrder(PayInfoCancelDTO dto) {
        PayInfo payInfo = this.getOne(Wrappers.<PayInfo>lambdaQuery().eq(PayInfo::getOrderNo, dto.getOrderNo()));
        if (null != payInfo && payInfo.getPayStatus().equals(PayStatusEnum.PAY_ING.getCode())) {
            log.info("取消订单任务--订单不为空！");
            if (payInfo.getPayType().equals(DeviceResourcesEnum.VOICE.getCode())) {
                //语音包
                Map<String, List<Long>> tagCouponIdMap = this.getVoiceBuyInfo(payInfo.getId());
                if (tagCouponIdMap.size() > 0) {
                    for (Map.Entry<String, List<Long>> entry : tagCouponIdMap.entrySet()) {
                        deviceCouponRelService.updateRelUsedByIds(entry.getValue(), entry.getKey(), Boolean.FALSE, null, DeviceResourcesEnum.VOICE.getCode());
                    }
                }
                payInfo.setPayStatus(PayStatusEnum.CANCEL.getCode());
                this.updateById(payInfo);
            }
            if (payInfo.getPayType().equals(DeviceResourcesEnum.LOCAL.getCode())) {
                //本地网盘
                this.updateSkydrivePayInfo(payInfo, DeviceResourcesEnum.LOCAL.getCode());
            } else {
                //国际网盘
                this.updateSkydrivePayInfo(payInfo, DeviceResourcesEnum.INTER.getCode());
            }
        }
        return ResponseWrap.<Void>instance().ok();
    }

    @Override
    public ResponseWrap<PageVo<PayInfoCancelVO>> getConsumePage(PayInfoCancelDTO dto) {
        //构建分页查询
        Long endPageSize = dto.getPageNum() * dto.getPageSize().longValue();
        Long startPageSize = (dto.getPageNum() - 1) * dto.getPageSize().longValue();

        //查询列表
        List<PayInfoCancelVO> list = baseMapper.queryList(dto, endPageSize, startPageSize);
        //获取渠道名 返回VO
        List<PayInfoCancelVO> collect = list.stream().map(this::getConsumeInfo).collect(Collectors.toList());
        //封装为Page返回对象
        PageVo<PayInfoCancelVO> pageVo = new PageVo<>();
        pageVo.setData(collect);
        pageVo.setPageNum(Long.valueOf(dto.getPageNum()));
        pageVo.setPageSize(Long.valueOf(dto.getPageSize()));
        //总数
        pageVo.setTotal(baseMapper.queryListCount(dto));
        return ResponseWrap.<PageVo<PayInfoCancelVO>>instance().ok(pageVo);
    }

    @Override
    public List<PayInfo> getListByUser(String userId) {
        return this.list(Wrappers.<PayInfo>lambdaQuery().eq(PayInfo::getUserId, userId));
    }

    private PayInfoCancelVO getConsumeInfo(PayInfoCancelVO vo) {
        vo.setDeviceTypeName(deviceTypeService.getOne(Wrappers.<DeviceType>lambdaQuery().
                eq(DeviceType::getId, vo.getDeviceTypeId())).getName());
        vo.setDeviceTypeName(remoteRegionApi.getRegion(GetRegionDTO
                .builder()
                .regionId(vo.getRegionId()).build())
                .getData()
                .getName());
        String userId = cloudManagerDeviceMatchMapper.getUserId(CloudManagerDeviceMatch.builder().deviceTag(vo.getDeviceTag()).build());
        if (null == userId) {
            return vo;
        }
        vo.setWallet(remoteUserWalletInfoApi.getWalletByUserId(userId).getData().getBalance());
        return vo;
    }

    /**
     * 保存购买记录
     */
    @SneakyThrows
    private void addBuyInfo(PayOrderDTO dto, MealParam param, Long payOrderId,
                            DeviceResourcesEnum deviceResourcesEnum) {
        String activityIds = null;
        if (CollectionUtils.isNotEmpty(dto.getCouponIdList())) {
            activityIds = JSONArray.toJSONString(dto.getCouponIdList());
            //修改设备优惠劵关联数据为已使用状态
            boolean updateStatus = deviceCouponRelService.updateRelUsedByIds(dto.getCouponIdList(), dto.getDeviceTag(),
                    Boolean.TRUE, LocalDateTime.now(), param.getResourceType());
            if (!updateStatus) {
                throw new ForbiddenException("更新优惠劵状态失败！");
            }
        }
//        //添加购买记录
//        if (DeviceResourcesEnum.VOICE.equals(deviceResourcesEnum)) {
//            //添加语音购买记录
//            AddVoiceDTO voiceDTO = new AddVoiceDTO();
//            voiceDTO.setDeviceTag(dto.getDeviceTag());
//            voiceDTO.setPayChannel(dto.getPayChannel());
//            voiceDTO.setVoiceMealId(param.getMealId());
//            //支付订单id
//            voiceDTO.setPayOrderId(payOrderId);
//            voiceDTO.setAccount(dto.getAccount());
//            voiceDTO.setActualPrice(param.getActualPrice());
//            voiceDTO.setActivityIds(activityIds);
//            voiceBuyInfoService.addBuyInfo(voiceDTO);
//        } else {
//            //添加网盘购买记录
//            AddSkydriveDTO skydriveDTO = new AddSkydriveDTO();
//            skydriveDTO.setAccount(dto.getAccount());
//            skydriveDTO.setActualPrice(param.getActualPrice());
//            skydriveDTO.setDeviceTag(dto.getDeviceTag());
//            skydriveDTO.setPayChannel(dto.getPayChannel());
//            //支付订单id
//            skydriveDTO.setPayOrderId(payOrderId);
//            skydriveDTO.setSkydriveMealId(param.getMealId());
//            skydriveDTO.setType(param.getResourceType());
//            skydriveDTO.setActivityIds(activityIds);
//            skydriveBuyInfoService.addBuyInfo(skydriveDTO);
//        }
    }

    /**
     * 校验套餐数据
     *
     * @param dto
     * @param param
     * @param deviceResourcesEnum
     * @return
     */
    private ResponseWrap checkMeal(PayOrderDTO dto, MealParam param, DeviceResourcesEnum deviceResourcesEnum, PayInfo payInfo) {
        param.setResourceType(dto.getResourceType());
        switch (deviceResourcesEnum) {
            case VOICE:
                //语音包
                ResponseWrap<VoiceMeal> voiceMealResponseWrap = remoteVoiceMealApi.getMealById(dto.getMealId());
                if (HttpStatus.OK.value() != voiceMealResponseWrap.getCode().intValue()) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询套餐信息失败！");
                }
                VoiceMeal voiceMeal = voiceMealResponseWrap.getData();
                if (null == voiceMeal) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "套餐信息不存在！");
                }
                BeanUtils.copyProperties(voiceMeal, param);
                param.setSize(voiceMeal.getTime());
                param.setMealId(voiceMeal.getId());
                break;
            case LOCAL:
                //网盘
                ResponseWrap<SkydriveMeal> skydriveMealResponseWrap = remoteSkydriveMealApi.getMealById(dto.getMealId());
                if (HttpStatus.OK.value() != skydriveMealResponseWrap.getCode().intValue()) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询套餐信息失败！");
                }
                SkydriveMeal skydriveMeal = skydriveMealResponseWrap.getData();
                if (null == skydriveMeal) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "套餐信息不存在！");
                }
                BeanUtils.copyProperties(skydriveMeal, param);
                param.setMealId(skydriveMeal.getId());
                break;
            case VIP:
                ResponseWrap<TransVipPriceVO> vipPrince = remoteTransVipPriceApi.getVipPrince(dto.getMealId().intValue());
                if (!Objects.equals(HttpStatus.OK.value(), vipPrince.getCode())) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询套餐信息失败！");
                }
                TransVipPriceVO transVipPriceVO = vipPrince.getData();
                if (null == transVipPriceVO) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "套餐信息不存在！");
                }
                param.setActualPrice(transVipPriceVO.getActualAmt());
                param.setPayAmt(transVipPriceVO.getPayAmt());
                param.setVipTimes(transVipPriceVO.getTime());
                param.setRegionId(transVipPriceVO.getRegionId());
                param.setOriginalPrice(transVipPriceVO.getActualAmt());
                param.setDiscountDetail(transVipPriceVO.getDiscountAmt());
                param.setDiscountType("NONE");
                break;
            case YUN_COIN:
                PayCoinMealQueryDTO payCoinMealQueryDTO = new PayCoinMealQueryDTO();
                payCoinMealQueryDTO.setMealId(dto.getMealId().intValue());
                payCoinMealQueryDTO.setUserId(payInfo.getUserId());
                ResponseWrap<CoinMealVO> coinMealResponse = remotePayCoinApi.getMealById(payCoinMealQueryDTO);
                if (!Objects.equals(HttpStatus.OK.value(), coinMealResponse.getCode())) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询套餐信息失败！");
                }
                CoinMealVO coinMeal = coinMealResponse.getData();
                if (null == coinMeal) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "套餐信息不存在！");
                }
                //如果有优惠，则取优惠价格
                if (coinMeal.getHasDiscount()) {
                    param.setPayAmt(coinMeal.getActualPrice());
                } else {
                    param.setPayAmt(coinMeal.getOriginalPrice());
                }
                param.setActualPrice(coinMeal.getActualPrice() == null ? BigDecimal.ZERO : coinMeal.getActualPrice());
                param.setDiscountType(DiscountTypeEnum.REDUCE.getCode());
                param.setOriginalPrice(coinMeal.getOriginalPrice());
                param.setDiscountDetail(coinMeal.getDiscountDetail() == null ? BigDecimal.ZERO : coinMeal.getDiscountDetail());
                param.setCoinNum(coinMeal.getCoinNum());
                break;
        }
        return null;
    }

    /**
     * 校验活动信息
     */
    @SneakyThrows
    private ResponseWrap checkCoupon(PayOrderDTO dto, MealParam param) {
        if (CollectionUtils.isNotEmpty(dto.getCouponIdList())) {
            //校验优惠劵是否存在
//            boolean checkResult = deviceCouponRelService.checkCoupon(dto.getCouponIdList(), dto.getResourceType(), dto.getDeviceTag());
//            if (!checkResult) {
//                return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "优惠劵信息有误！");
//            }
            //校验活动
            List<Long> couponIdList = dto.getCouponIdList();
            if (CollectionUtils.isNotEmpty(couponIdList)) {
                //活动信息不为空，则校验活动
                CouponIdsAndTypeDTO typeDTO = new CouponIdsAndTypeDTO();
                typeDTO.setCouponIds(couponIdList);
                typeDTO.setCouponType(param.getResourceType());
                ResponseWrap<List<CouponDetailVO>> responseWrap = remoteActivityApi.getCouponListByIdsAndType(typeDTO);
                if (HttpStatus.OK.value() != responseWrap.getCode().intValue()) {
                    return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询优惠信息失败！");
                }
                List<CouponDetailVO> list = responseWrap.getData();
                //计算金额
                BigDecimal actualPrice = param.getActualPrice();
                for (CouponDetailVO detailVO : list) {
                    String discountType = detailVO.getDiscountType();
                    actualPrice = CalcAmountUtils.calcActualPrice(DiscountTypeEnum.checkCode(discountType), actualPrice, detailVO.getDiscountDetail());
                }
                param.setActualPrice(actualPrice);
            }
            if (param.getActualPrice().compareTo(BigDecimal.ZERO) <= 0) {
                log.info("计算金额为：{}", param.getActualPrice().toString());
                param.setActualPrice(BigDecimal.ZERO);
            }
        }
        return null;
    }

    /**
     * 发送mq消息
     *
     * @param deviceTag
     * @param orderId
     * @param orderStatus
     * @param orderQrCode
     */
    private void coverMQPayMessage(String deviceTag, String orderId, String orderStatus, String orderQrCode) {
        WebSocketBinding binding = remoteWSBindingApi.query(WSBindingQueryDTO.builder().serverCode(WebSocketServerEnum.pay.name()).build()).getData();

        if (null == binding) {
            log.info("支付MQ推送失败，没有服务对应绑定的ACTION, serverCode:{}", WebSocketServerEnum.pay.name());
            return;
        }
        MQPayDTO build = MQPayDTO.builder().orderId(orderId).orderStatus(orderStatus).orderQrCode(orderQrCode).build();
        BaseModel data = BaseModel.builder().action(binding.getAction()).code(HttpStatus.OK.value()).data(build).build();

        JSONObject jsonObject = new JSONObject();
        jsonObject.put("data", data);
        jsonObject.put("deviceTag", deviceTag);
        jsonObject.put("action", binding.getAction());
        //推送信息通知app
        rabbitTemplate.convertAndSend(QueueConstants.PUSH_QUEUE, jsonObject.toJSONString());
    }

    private void updateSkydrivePayInfo(PayInfo skydrivePayInfo, String skydriveType) {
        if (null != skydrivePayInfo) {
            Map<String, List<Long>> tagCouponIdMap = this.getSkydriveBuyInfo(skydrivePayInfo.getId(), skydriveType);
            if (tagCouponIdMap.size() > 0) {
                for (Map.Entry<String, List<Long>> entry : tagCouponIdMap.entrySet()) {
                    deviceCouponRelService.updateRelUsedByIds(entry.getValue(), entry.getKey(), Boolean.FALSE, null, skydriveType);
                }
            }
            skydrivePayInfo.setPayStatus(PayStatusEnum.PAY_FAIL.getCode());
            this.updateById(skydrivePayInfo);
        }
    }


    /**
     * 获取语音包购买记录
     *
     * @return
     */
    private Map<String, List<Long>> getVoiceBuyInfo(Long payOrderId) {
        List<VoiceBuyInfo> voiceBuyInfoList = voiceBuyInfoService.list(Wrappers.<VoiceBuyInfo>lambdaQuery()
                .isNotNull(VoiceBuyInfo::getActivityIds)
                .eq(VoiceBuyInfo::getPayOrderId, payOrderId)
        );
        Map<String, List<Long>> tagCouponIdMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(voiceBuyInfoList)) {
            Map<String, List<VoiceBuyInfo>> tagListMap = voiceBuyInfoList.stream().collect(Collectors.groupingBy(VoiceBuyInfo::getDeviceTag));
            for (Map.Entry<String, List<VoiceBuyInfo>> entry : tagListMap.entrySet()) {
                List<String> collect = entry.getValue().stream().map(VoiceBuyInfo::getActivityIds).collect(Collectors.toList());
                List<Long> couponIdLongList = new ArrayList<>();
                for (String couponIds : collect) {
                    List couponIdList = JSONArray.parseObject(couponIds, List.class);
                    for (Object couponId : couponIdList) {
                        couponIdLongList.add(Long.valueOf(couponId.toString()));
                    }
                }
                couponIdLongList = couponIdLongList.stream().distinct().collect(Collectors.toList());
                tagCouponIdMap.put(entry.getKey(), couponIdLongList);
            }
        }
        return tagCouponIdMap;
    }

    /**
     * 获取网盘购买记录
     *
     * @param payOrderId
     * @return
     */
    private Map<String, List<Long>> getSkydriveBuyInfo(Long payOrderId, String skydriveType) {
        List<SkydriveBuyInfo> skydriveBuyInfoList = skydriveBuyInfoService.list(Wrappers.<SkydriveBuyInfo>lambdaQuery()
                .eq(SkydriveBuyInfo::getType, skydriveType)
                .isNotNull(SkydriveBuyInfo::getActivityIds)
                .eq(SkydriveBuyInfo::getPayOrderId, payOrderId)
        );
        Map<String, List<Long>> tagCouponIdMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(skydriveBuyInfoList)) {
            Map<String, List<SkydriveBuyInfo>> tagListMap = skydriveBuyInfoList.stream().collect(Collectors.groupingBy(SkydriveBuyInfo::getDeviceTag));
            for (Map.Entry<String, List<SkydriveBuyInfo>> entry : tagListMap.entrySet()) {
                List<String> collect = entry.getValue().stream().map(SkydriveBuyInfo::getActivityIds).collect(Collectors.toList());
                List<Long> couponIdLongList = new ArrayList<>();
                for (String couponIds : collect) {
                    List couponIdList = JSONArray.parseObject(couponIds, List.class);
                    for (Object couponId : couponIdList) {
                        couponIdLongList.add(Long.valueOf(couponId.toString()));
                    }
                }
                couponIdLongList = couponIdLongList.stream().distinct().collect(Collectors.toList());
                tagCouponIdMap.put(entry.getKey(), couponIdLongList);
            }
        }
        return tagCouponIdMap;
    }

}
