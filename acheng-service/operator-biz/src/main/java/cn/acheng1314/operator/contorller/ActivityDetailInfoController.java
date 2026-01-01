package cn.acheng1314.operator.contorller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.annotations.CheckActivityParam;
import cn.acheng1314.operator.dto.*;
import cn.acheng1314.operator.entity.ActivityDetailInfo;
import cn.acheng1314.operator.service.IActivityDetailInfoService;
import cn.acheng1314.operator.service.ICouponResourceService;
import cn.acheng1314.operator.vo.ActivityDetaiInfoVO;
import cn.acheng1314.operator.vo.CouponDetailVO;
import cn.acheng1314.operator.vo.EditStatusVO;
import cn.acheng1314.operator.vo.ResourceDetailVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import io.swagger.annotations.ApiOperation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 活动明细控制器
 */
@RestController
@RequestMapping("/activity/detail")
public class ActivityDetailInfoController {

    @Autowired
    private IActivityDetailInfoService activityDetailInfoService;

    @Autowired
    private ICouponResourceService couponResourceService;

    @ApiOperation(value = "添加活动信息")
    @PostMapping("/add")
    @CheckActivityParam
    public ResponseWrap<ActivityDetailInfo> add(@Validated @RequestBody AddActivityDetailDTO dto) {
        return activityDetailInfoService.addActivity(dto);
    }

    @ApiOperation(value = "启用/禁用活动")
    @PostMapping("/editStatus")
    public ResponseWrap<Void> editStatus(@Validated @RequestBody EditStatusVO dto) {
        return activityDetailInfoService.editStatus(dto);
    }

    @ApiOperation(value = "分页查询活动信息")
    @PostMapping("/page")
    public ResponseWrap<PageVo<ActivityDetaiInfoVO>> page(@Validated @RequestBody ActivityDetailPageDTO dto) {
        return activityDetailInfoService.findPage(dto);
    }

    @ApiOperation(value = "根据活动id查询活动信息列表")
    @PostMapping("/getDetailListByIds")
    public ResponseWrap<List<ActivityDetaiInfoVO>> getDetailListByIds(@Validated @RequestBody ActivityDetailIdsDTO dto) {
        return activityDetailInfoService.getDetailListByIds(dto.getDetailIds());
    }

    @ApiOperation(value = "根据设备信息查询信息列表")
    @PostMapping("/getActivityByDeviceInfo")
    public ResponseWrap<List<ActivityDetaiInfoVO>> getActivityByDeviceInfo(@Validated @RequestBody GetActivityByDeviceInfoDTO dto) {
        return activityDetailInfoService.getActivityByDeviceInfo(dto);
    }

    @ApiOperation(value = "根据优惠劵id查询优惠劵信息列表")
    @PostMapping("/getCouponListByIds")
    public ResponseWrap<List<CouponDetailVO>> getCouponListByIds(@Validated @RequestBody CouponIdsDTO dto) {
        return couponResourceService.getCouponListByIds(dto.getCouponIds());
    }

    /**
     * 根据优惠劵id和优惠劵类型查询优惠劵信息列表
     *
     * @param dto
     * @return
     */
    @PostMapping("/getCouponListByIdsAndType")
    public ResponseWrap<List<CouponDetailVO>> getCouponListByIdsAndType(@Validated @RequestBody CouponIdsAndTypeDTO dto) {
        if(CollectionUtils.isEmpty(dto.getCouponIds())) {
            return ResponseWrap.<List<CouponDetailVO>>instance().initHttpCode(HttpStatus.NOT_FOUND,"优惠劵id不能为空！");
        }
        return couponResourceService.getCouponListByIdsAndType(dto.getCouponIds(),dto.getCouponType());
    }

    /**
     * 根据设备类型或区域信息查询活动信息
     */
    @PostMapping("/getActivityByRegionOrType")
    public ResponseWrap<List<ResourceDetailVO>> getActivityByRegionOrType(@Validated @RequestBody GetActivityByRegionOrTypeDTO dto) {
        return activityDetailInfoService.getActivityByRegionOrType(dto);
    }

}
