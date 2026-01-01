package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.*;
import cn.acheng1314.device.entity.DeviceSkydriveBalance;
import cn.acheng1314.device.entity.DeviceSkydriveUseLog;
import cn.acheng1314.device.entity.SkydriveBuyInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 网盘服务
 */
@FeignClient(contextId = "remoteSkydriveApi", value = "acheng-device")
public interface RemoteSkydriveApi {

    /**
     * 添加购买记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydrive/buy/addBuyInfoAndBalance")
    @ResponseBody
    ResponseWrap<SkydriveBuyInfo> addBuyInfoAndBalance(@Validated @RequestBody AddSkydriveDTO dto);

    /**
     * 添加使用记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydrive/log/add")
    @ResponseBody
    ResponseWrap<DeviceSkydriveUseLog> logAdd(@Validated @RequestBody AddSkydriveUseDTO dto);

    /**
     * 分页查询网盘购买记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydrive/buy/page")
    @ResponseBody
    ResponseWrap buyPage(@Validated @RequestBody SkydriveBuyInfoPageDTO dto);

    /**
     * 分页查询网盘使用记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydrive/log/page")
    @ResponseBody
    ResponseWrap logPage(@Validated @RequestBody SkydriveUseLogPageDTO dto);

    /**
     * 根据套餐id查询网盘购买记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydrive/buy/getBuyInfoByMealIds")
    ResponseWrap<List<SkydriveBuyInfo>> getBuyInfoByMealIds(@Validated @RequestBody MealIdsDTO dto);

    /**
     * 根据id查询网盘使用记录
     *
     * @param id
     * @return
     */
    @GetMapping("/skydrive/getSkydriveLogById/{id}")
    ResponseWrap<DeviceSkydriveUseLog> getSkydriveLogById(@PathVariable("id") String id);

    /**
     * 网盘消费
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydrive/consume")
    @ResponseBody
    ResponseWrap<DeviceSkydriveBalance> consume(@Validated @RequestBody ReduceSkydriveBalanceDTO dto);

    /**
     * 网盘余额退回
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydrive/reFound")
    @ResponseBody
    ResponseWrap<Boolean> reFound(@Validated @RequestBody ReFoundSkydriveBalanceDTO dto);
}
