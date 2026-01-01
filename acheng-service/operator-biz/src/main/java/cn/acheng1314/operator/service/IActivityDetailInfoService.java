package cn.acheng1314.operator.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.operator.dto.ActivityDetailPageDTO;
import cn.acheng1314.operator.dto.AddActivityDetailDTO;
import cn.acheng1314.operator.dto.GetActivityByDeviceInfoDTO;
import cn.acheng1314.operator.dto.GetActivityByRegionOrTypeDTO;
import cn.acheng1314.operator.entity.ActivityDetailInfo;
import cn.acheng1314.operator.vo.ActivityDetaiInfoVO;
import cn.acheng1314.operator.vo.EditStatusVO;
import cn.acheng1314.operator.vo.ResourceDetailVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IActivityDetailInfoService extends IService<ActivityDetailInfo> {
    ResponseWrap<ActivityDetailInfo> addActivity(AddActivityDetailDTO dto);

    ResponseWrap<PageVo<ActivityDetaiInfoVO>> findPage(ActivityDetailPageDTO dto);

    ResponseWrap<List<ActivityDetaiInfoVO>> getDetailListByIds(List<Long> detailIds);

    ResponseWrap<Void> editStatus(EditStatusVO dto);

    ResponseWrap<List<ActivityDetaiInfoVO>> getActivityByDeviceInfo(GetActivityByDeviceInfoDTO dto);

    List<ActivityDetailInfo> getActivityByIds(List<Long> activityIds);

    ResponseWrap<List<ResourceDetailVO>> getActivityByRegionOrType(GetActivityByRegionOrTypeDTO dto);

    List<ActivityDetailInfo> getExpireActivityList();

}
