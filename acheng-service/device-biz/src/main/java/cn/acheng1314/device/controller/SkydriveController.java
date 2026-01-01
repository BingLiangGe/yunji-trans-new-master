package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.constant.PayStatusEnum;
import cn.acheng1314.device.dto.OrderRecordPageDTO;
import cn.acheng1314.device.dto.skydrive.*;
import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.entity.DeviceSkydriveUseLog;
import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.device.entity.SkydriveBuyInfo;
import cn.acheng1314.device.service.IDeviceSkydriveBalanceService;
import cn.acheng1314.device.service.IDeviceSkydriveUseLogService;
import cn.acheng1314.device.service.IPayInfoService;
import cn.acheng1314.device.service.ISkydriveBuyInfoService;
import cn.acheng1314.device.vo.OrderRecordPageVO;
import cn.acheng1314.device.vo.SkydriveBuyDetail;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.entity.SkydriveMeal;
import cn.acheng1314.operator.feign.RemoteSkydriveMealApi;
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
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/skydrive")
@Api("网盘购买记录控制器")
public class SkydriveController {

    @Autowired
    private ISkydriveBuyInfoService skydriveBuyInfoService;

    @Autowired
    private IDeviceSkydriveUseLogService deviceSkydriveUseLogService;

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;

    @Autowired
    private IPayInfoService payInfoService;

    @Autowired
    private RemoteSkydriveMealApi remoteSkydriveMealApi;

    @ApiOperation(value = "添加购买记录并增加余额")
    @PostMapping("/buy/addBuyInfoAndBalance")
    public ResponseWrap<SkydriveBuyInfo> addBuyInfoAndBalance(@Validated @RequestBody AddSkydriveDTO dto) {
        return skydriveBuyInfoService.addSkydriveBuyInfoAndBalance(dto);
    }

    @ApiOperation(value = "添加购买记录")
    @PostMapping("/buy/addBuyInfo")
    @SneakyThrows
    public ResponseWrap<SkydriveBuyInfo> addBuyInfo(AddSkydriveDTO dto) {
        return ResponseWrap.<SkydriveBuyInfo>instance().wrap(skydriveBuyInfoService.addBuyInfo(dto), "添加购买记录成功！");
    }

    @ApiOperation(value = "分页查询网盘购买记录")
    @PostMapping("/buy/page")
    public ResponseWrap<PageVo<SkydriveBuyDetail>> buyPage(@Validated @RequestBody SkydriveBuyInfoPageDTO dto) {
        return skydriveBuyInfoService.findPage(dto);
    }

    @ApiOperation(value = "分页查询网盘使用记录")
    @PostMapping("/log/page")
    public ResponseWrap<PageVo<DeviceSkydriveUseLog>> logPage(@Validated @RequestBody SkydriveUseLogPageDTO dto) {
        return deviceSkydriveUseLogService.findPage(dto);
    }

    @ApiOperation(value = "根据套餐id查询网盘购买记录")
    @PostMapping("/buy/getBuyInfoByMealIds")
    public ResponseWrap<List<SkydriveBuyInfo>> getBuyInfoByMealIds(@Validated @RequestBody MealIdsDTO dto) {
        if (CollectionUtils.isEmpty(dto.getMealIds())) {
            return ResponseWrap.<List<SkydriveBuyInfo>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "套餐id不能为空！");
        }
        return skydriveBuyInfoService.getBuyInfoByMealIds(dto.getMealIds());
    }

    @ApiOperation(value = "根据id查询网盘使用记录")
    @GetMapping("/getSkydriveLogById/{id}")
    public ResponseWrap getSkydriveLogById(@PathVariable("id") String id) {
        return ResponseWrap.<DeviceSkydriveUseLog>instance().wrap(deviceSkydriveUseLogService.getById(id), "查询成功！");
    }

    @ApiOperation(value = "网盘消费")
    @PostMapping("/consume")
    public ResponseWrap<DeviceSkydriveBalance> consume(@Validated @RequestBody ReduceSkydriveBalanceDTO dto) {
        return deviceSkydriveBalanceService.reduceBalance(dto);
    }

    @ApiOperation(value = "网盘余额退回")
    @PostMapping("/reFound")
    public ResponseWrap<Boolean> reFound(@Validated @RequestBody ReFoundSkydriveBalanceDTO dto) {
        DeviceSkydriveBalance one = deviceSkydriveBalanceService.getOne(Wrappers.<DeviceSkydriveBalance>lambdaQuery()
                .eq(DeviceSkydriveBalance::getDeviceTag, dto.getDeviceTag())
                .eq(DeviceSkydriveBalance::getRegionId, dto.getRegionId())
                .eq(DeviceSkydriveBalance::getType, dto.getType())
        );
        one.setUsedSize(one.getUsedSize().subtract(dto.getFileSize()).setScale(2, BigDecimal.ROUND_HALF_UP));
        one.setAvailableSize(one.getAvailableSize().add(dto.getFileSize()).setScale(2, BigDecimal.ROUND_HALF_UP));
        deviceSkydriveBalanceService.updateById(one);
        return ResponseWrap.<Boolean>instance().ok();
    }

    @ApiOperation(value = "网盘购买记录")
    @PostMapping("/orderRecordPage")
    public ResponseWrap<PageVo<OrderRecordPageVO>> orderRecord(@Validated @RequestBody OrderRecordPageDTO dto) {
        IPage<OrderRecordPageVO> page = payInfoService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<PayInfo>lambdaQuery()
                        .eq(PayInfo::getDeviceTag, dto.getDeviceTag())
                        .eq(PayInfo::getPayType, DeviceResourcesEnum.LOCAL.getCode())
                        .and(wrapper -> wrapper.eq(PayInfo::getPayStatus, PayStatusEnum.PAY_FAIL.getCode()).or().eq(PayInfo::getPayStatus, PayStatusEnum.PAY_SUCCESS.getCode()))
                        .orderByDesc(PayInfo::getCreateTime))
                .convert(item -> {
                    SkydriveBuyInfo skydriveBuyInfo = skydriveBuyInfoService.getOne(Wrappers.<SkydriveBuyInfo>lambdaQuery().eq(SkydriveBuyInfo::getPayOrderId, item.getId()));
                    SkydriveMeal skydriveMeal = remoteSkydriveMealApi.getMealById(skydriveBuyInfo.getSkydriveMealId()).getData();
                    return OrderRecordPageVO.builder(item, skydriveMeal.getTimeLength());
                });
        return ResponseWrap.<OrderRecordPageVO>instance().coverToPage(page, "成功");
    }
}
