package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.dto.OrderRecordPageDTO;
import cn.acheng1314.device.dto.skydrive.MealIdsDTO;
import cn.acheng1314.device.dto.voice.*;
import cn.acheng1314.device.entity.DeviceVoiceBalance;
import cn.acheng1314.device.entity.DeviceVoiceUseLog;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.entity.VoiceBuyInfo;
import cn.acheng1314.device.service.IDeviceVoiceBalanceService;
import cn.acheng1314.device.service.IDeviceVoiceUseLogService;
import cn.acheng1314.device.service.IPayInfoService;
import cn.acheng1314.device.service.IVoiceBuyInfoService;
import cn.acheng1314.device.vo.OrderRecordPageVO;
import cn.acheng1314.device.vo.VoiceBuyDetail;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.feign.RemoteVoiceMealApi;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/voice")
@Api("语音购买记录控制器")
public class VoiceController {

    @Autowired
    private IVoiceBuyInfoService voiceBuyInfoService;

    @Autowired
    private IDeviceVoiceUseLogService deviceVoiceUseLogService;

    @Autowired
    private IDeviceVoiceBalanceService deviceVoiceBalanceService;

    @Autowired
    private RemoteVoiceMealApi remoteVoiceMealApi;

    @Autowired
    private IPayInfoService payInfoService;

    @ApiOperation(value = "添加购买记录并增加余额")
    @PostMapping("/buy/addBuyInfoAndBalance")
    @SneakyThrows
    public ResponseWrap addBuyInfoAndBalance(@Validated @RequestBody AddVoiceDTO dto) {
        return voiceBuyInfoService.addBuyInfoAndBalance(dto);
    }

    @ApiOperation(value = "添加购买记录")
    @PostMapping("/buy/addBuyInfo")
    @SneakyThrows
    public ResponseWrap<VoiceBuyInfo> addBuyInfo(AddVoiceDTO dto) {
        return ResponseWrap.<VoiceBuyInfo>instance().wrap(voiceBuyInfoService.addBuyInfo(dto), "添加购买记录成功！");
    }

    @ApiOperation(value = "分页查询语音包购买记录")
    @PostMapping("/buy/page")
    public ResponseWrap<PageVo<VoiceBuyDetail>> buyPage(@Validated @RequestBody VoiceBuyInfoPageDTO dto) {
        return voiceBuyInfoService.findPage(dto);
    }

    @ApiOperation(value = "根据套餐id查询语音包购买记录")
    @PostMapping("/buy/getBuyInfoByMealIds")
    public ResponseWrap<List<VoiceBuyInfo>> getBuyInfoByMealId(@Validated @RequestBody MealIdsDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMealIds())) {
            return ResponseWrap.<List<VoiceBuyInfo>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "套餐id不能为空！");
        }
        return voiceBuyInfoService.getBuyInfoByMealIds(dto.getMealIds());
    }

    @ApiOperation(value = "分页查询语音使用记录")
    @PostMapping("/log/page")
    public ResponseWrap<PageVo<DeviceVoiceUseLog>> logPage(@Validated @RequestBody VoiceUseLogPageDTO dto) {
        return deviceVoiceUseLogService.findPage(dto);
    }

    @ApiOperation(value = "语言时长消费")
    @PostMapping("/consume")
    public ResponseWrap<DeviceVoiceBalance> consume(@Validated @RequestBody ReduceVoiceBalanceDTO dto) {
        return deviceVoiceBalanceService.reduceBalance(dto);
    }

    @ApiOperation(value = "语言时长退回")
    @PostMapping("/reFound")
    public ResponseWrap<Boolean> reFound(@Validated @RequestBody ReFoundVoiceBalanceDTO dto) {
        DeviceVoiceBalance one = deviceVoiceBalanceService.getOne(Wrappers.<DeviceVoiceBalance>lambdaQuery()
                .eq(DeviceVoiceBalance::getDeviceTag, dto.getDeviceTag())
                .eq(DeviceVoiceBalance::getRegionId, dto.getRegionId())
        );
        one.setUsedTime(one.getUsedTime().subtract(dto.getVoiceTime()).setScale(2, BigDecimal.ROUND_HALF_UP));
        one.setAvailableTime(one.getAvailableTime().add(dto.getVoiceTime()).setScale(2, BigDecimal.ROUND_HALF_UP));
        deviceVoiceBalanceService.updateById(one);
        return ResponseWrap.<Boolean>instance().ok();
    }

    @ApiOperation(value = "语音包购买记录")
    @PostMapping("/orderRecordPage")
    public ResponseWrap<PageVo<OrderRecordPageVO>> orderRecord(@Validated @RequestBody OrderRecordPageDTO dto) {
        IPage<OrderRecordPageVO> page = payInfoService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<PayInfo>lambdaQuery()
                        .eq(PayInfo::getDeviceTag, dto.getDeviceTag())
                        .eq(PayInfo::getPayType, DeviceResourcesEnum.VOICE.getCode())
                        .and(wrapper -> wrapper.eq(PayInfo::getPayStatus, PayStatusEnum.PAY_FAIL.getCode()).or().eq(PayInfo::getPayStatus, PayStatusEnum.PAY_SUCCESS.getCode()))
                        .orderByDesc(PayInfo::getCreateTime))
                .convert(item -> {
                    VoiceBuyInfo voiceBuyInfo = voiceBuyInfoService.getOne(Wrappers.<VoiceBuyInfo>lambdaQuery().eq(VoiceBuyInfo::getPayOrderId, item.getId()));
                    VoiceMeal voiceMeal = remoteVoiceMealApi.getMealById(voiceBuyInfo.getVoiceMealId()).getData();
                    return OrderRecordPageVO.builder(item, voiceMeal.getTimeLength());
                });
        return ResponseWrap.<OrderRecordPageVO>instance().coverToPage(page, "成功");
    }
}
