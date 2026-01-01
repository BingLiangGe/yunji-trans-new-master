package cn.acheng1314.device.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.MealIdsDTO;
import cn.acheng1314.device.dto.voice.*;
import cn.acheng1314.device.entity.DeviceVoiceBalance;
import cn.acheng1314.device.entity.DeviceVoiceUseLog;
import cn.acheng1314.device.entity.VoiceBuyInfo;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 语音包服务
 */
@FeignClient(contextId = "remoteVoiceApi", value = "acheng-device")
public interface RemoteVoiceApi {

    /**
     * 添加购买记录并增加余额
     *
     * @param dto
     * @return
     */
    @PostMapping("/voice/buy/addBuyInfoAndBalance")
    @ResponseBody
    ResponseWrap addBuyInfoAndBalance(@Validated @RequestBody AddVoiceDTO dto);

    /**
     * 分页查询语音包购买记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/voice/buy/page")
    @ResponseBody
    ResponseWrap buyPage(@Validated @RequestBody VoiceBuyInfoPageDTO dto);

    /**
     * 分页查询语音使用记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/voice/log/page")
    @ResponseBody
    ResponseWrap logPage(@Validated @RequestBody VoiceUseLogPageDTO dto);

    /**
     * 添加语音使用记录
     *
     * @param dto
     * @return
     */
    @PostMapping("/voice/log/add")
    @ResponseBody
    ResponseWrap<DeviceVoiceUseLog> logAdd(@Validated @RequestBody AddVoiceUseDTO dto);

    /**
     * 根据套餐id查询语音包购买记录
     *
     * @return
     */
    @PostMapping("/voice/buy/getBuyInfoByMealIds")
    @ResponseBody
    ResponseWrap<List<VoiceBuyInfo>> getBuyInfoByMealIds(@Validated @RequestBody MealIdsDTO dto);


    /**
     * 语音时长消费
     *
     * @param dto
     * @return
     */
    @PostMapping("/voice/consume")
    @ResponseBody
    ResponseWrap<DeviceVoiceBalance> consume(@Validated @RequestBody ReduceVoiceBalanceDTO dto);

    /**
     * 语音时长消费
     *
     * @param dto
     * @return
     */
    @PostMapping("/voice/reFound")
    @ResponseBody
    ResponseWrap<Boolean> reFound(@Validated @RequestBody ReFoundVoiceBalanceDTO dto);

}
