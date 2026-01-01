package cn.acheng1314.operator.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.vo.ActivityDetaiInfoVO;
import cn.acheng1314.operator.vo.CouponDetailVO;
import cn.acheng1314.operator.vo.EditStatusVO;
import cn.acheng1314.operator.vo.ResourceDetailVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.List;

/**
 * 运营活动服务
 */
@FeignClient(contextId = "remoteActivityApi", value = "acheng-operator")
public interface RemoteActivityApi {

    /**
     * 添加活动信息
     */
    @PostMapping("/activity/detail/add")
    @ResponseBody
    ResponseWrap add(@Validated @RequestBody AddActivityDetailDTO dto);

    /**
     * 删除活动信息
     */
    @PostMapping("/activity/detail/del")
    @ResponseBody
    ResponseWrap del(@Validated @RequestBody DelActivityDetailDTO dto);

    /**
     * 修改活动信息
     */
    @PostMapping("/activity/detail/edit")
    @ResponseBody
    ResponseWrap edit(@Validated @RequestBody EditActivityDetailDTO dto);

    /**
     * 分页查询活动信息
     */
    @PostMapping("/activity/detail/page")
    @ResponseBody
    ResponseWrap<PageVo<ActivityDetaiInfoVO>> page(@Validated @RequestBody ActivityDetailPageDTO dto);

    /**
     * 根据活动id查询活动信息列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/activity/detail/getDetailListByIds")
    @ResponseBody
    ResponseWrap<List<ActivityDetaiInfoVO>> getDetailListByIds(@Validated @RequestBody ActivityDetailIdsDTO dto);

    /**
     * 启用/禁用活动
     *
     * @param dto
     * @return
     */
    @PostMapping("/activity/detail/editStatus")
    @ResponseBody
    ResponseWrap editStatus(@Validated @RequestBody EditStatusVO dto);

    /**
     * 根据优惠劵id查询优惠劵信息列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/activity/detail/getCouponListByIds")
    ResponseWrap<List<CouponDetailVO>> getCouponListByIds(@Validated @RequestBody CouponIdsDTO dto);

    /**
     * 根据优惠劵id和优惠劵类型查询优惠劵信息列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/activity/detail/getCouponListByIdsAndType")
    ResponseWrap<List<CouponDetailVO>> getCouponListByIdsAndType(CouponIdsAndTypeDTO dto);

    /**
     * 根据设备类型或区域信息查询活动信息
     */
    @PostMapping("/activity/detail/getActivityByRegionOrType")
    ResponseWrap<List<ResourceDetailVO>> getActivityByRegionOrType(@Validated @RequestBody GetActivityByRegionOrTypeDTO dto);
}
