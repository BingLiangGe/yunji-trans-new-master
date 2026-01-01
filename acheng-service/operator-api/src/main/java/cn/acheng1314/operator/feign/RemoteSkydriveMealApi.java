package cn.acheng1314.operator.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.SkydriveMeal;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 网盘服务
 */
@FeignClient(contextId = "remoteSkydriveMealApi", value = "acheng-operator")
public interface RemoteSkydriveMealApi {

    /**
     * 添加网盘套餐
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydriveMeal/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody AddSkydriveMealDTO dto);

    /**
     * 修改网盘套餐
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydriveMeal/edit")
    @ResponseBody
    ResponseWrap edit(@Validated @RequestBody EditSkydriveMealDTO dto);

    /**
     * 删除网盘套餐
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydriveMeal/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelSkydriveMealDTO dto);

    /**
     * 分页查询网盘套餐列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydriveMeal/page")
    @ResponseBody
    ResponseWrap page(@Validated @RequestBody SkydriveMealPageDTO dto);

    /**
     * 根据套餐id查询网盘套餐
     *
     * @param mealId
     * @return
     */
    @GetMapping("/skydriveMeal/getMealById/{mealId}")
    @ResponseBody
    ResponseWrap<SkydriveMeal> getMealById(@PathVariable("mealId") Long mealId);

    /**
     * 根据套餐id查询网盘套餐列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydriveMeal/getMealListByIds")
    @ResponseBody
    ResponseWrap<List<SkydriveMeal>> getMealListByIds(@Validated @RequestBody MealIdsDTO dto);

    /**
     * 根据区域id查询网盘套餐列表
     *
     * @param regionId
     * @return
     */
    @GetMapping("/skydriveMeal/getMealListByRegionId/{regionId}")
    ResponseWrap<List<SkydriveMeal>> getMealListByRegionId(@PathVariable("regionId") Integer regionId);


    /**
     * 根据网盘类型和区域id查询网盘套餐列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/skydriveMeal/getMealListByTypeAndRegion")
    ResponseWrap<List<SkydriveMeal>> getMealListByTypeAndRegion(@Validated @RequestBody GetSkydriveMealByTypeDTO dto);

}
