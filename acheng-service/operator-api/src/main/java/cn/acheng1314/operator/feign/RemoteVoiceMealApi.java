package cn.acheng1314.operator.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.vo.VoiceMealRespVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 语音包服务
 */
@FeignClient(contextId = "remoteVoiceMealApi", value = "acheng-operator")
public interface RemoteVoiceMealApi {

    /**
     * 添加语音包套餐
     *
     * @param dto
     * @return
     */
    @PostMapping("/voiceMeal/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody AddVoiceMealDTO dto);

    /**
     * 修改语音包套餐
     *
     * @param dto
     * @return
     */
    @PostMapping("/voiceMeal/edit")
    @ResponseBody
    ResponseWrap edit(@Validated @RequestBody EditVoiceMealDTO dto);

    /**
     * 删除语音包套餐
     *
     * @param dto
     * @return
     */
    @PostMapping("/voiceMeal/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelVoiceMealDTO dto);

    /**
     * 分页查询语音包套餐列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/voiceMeal/page")
    @ResponseBody
    ResponseWrap<PageVo<VoiceMealRespVO>> page(@Validated @RequestBody VoiceMealPageDTO dto);

    /**
     * 根据套餐id查询语音包套餐
     *
     * @param mealId
     * @return
     */
    @GetMapping("/voiceMeal/getMealById/{mealId}")
    @ResponseBody
    ResponseWrap<VoiceMeal> getMealById(@PathVariable("mealId") Long mealId);

    /**
     * 根据套餐id查询语音包套餐列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/voiceMeal/getMealListByIds")
    @ResponseBody
    ResponseWrap<List<VoiceMeal>> getMealListByIds(@Validated @RequestBody MealIdsDTO dto);

    /**
     * 根据区域id查询语音包套餐列表
     *
     * @param regionId
     * @return
     */
    @GetMapping("/voiceMeal/getMealListByRegionId/{regionId}")
    ResponseWrap<List<VoiceMeal>> getMealListByRegionId(@PathVariable("regionId") Integer regionId);

}
