package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.voice.AddVoiceDTO;
import cn.acheng1314.device.dto.voice.VoiceBuyInfoPageDTO;
import cn.acheng1314.device.entity.VoiceBuyInfo;
import cn.acheng1314.device.mapper.VoiceBuyInfoMapper;
import cn.acheng1314.device.service.IDeviceVoiceBalanceService;
import cn.acheng1314.device.service.IVoiceBuyInfoService;
import cn.acheng1314.device.vo.ActivityInfo;
import cn.acheng1314.device.vo.VoiceBuyDetail;
import cn.acheng1314.operator.constant.DeviceResourcesEnum;
import cn.acheng1314.operator.dto.CouponIdsAndTypeDTO;
import cn.acheng1314.operator.dto.MealIdsDTO;
import cn.acheng1314.operator.entity.VoiceMeal;
import cn.acheng1314.operator.feign.RemoteActivityApi;
import cn.acheng1314.operator.feign.RemoteVoiceMealApi;
import cn.acheng1314.operator.vo.CouponDetailVO;
import cn.acheng1314.region.dto.RegionListDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.alibaba.fastjson.JSONArray;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Transactional(rollbackFor = Exception.class)
@Service
public class VoiceBuyInfoServiceImpl extends ServiceImpl<VoiceBuyInfoMapper, VoiceBuyInfo> implements IVoiceBuyInfoService {
    @Autowired
    private IDeviceVoiceBalanceService deviceVoiceDurationService;

    @Autowired
    private RemoteVoiceMealApi remoteVoiceMealApi;
    @Autowired
    private RemoteActivityApi remoteActivityApi;
    @Autowired
    private RemoteRegionApi remoteRegionApi;

    /**
     * 添加语音购买记录并增加余额
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap addBuyInfoAndBalance(AddVoiceDTO dto) {
        VoiceBuyInfo info = new VoiceBuyInfo();
        BeanUtils.copyProperties(dto, info);
        //查询语音包套餐
        ResponseWrap<VoiceMeal> voiceMealResponseWrap = remoteVoiceMealApi.getMealById(dto.getVoiceMealId());
        if (HttpStatus.OK.value() != voiceMealResponseWrap.getCode().intValue()) {
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "语音包信息不存在！");
        }
        VoiceMeal voiceMeal = voiceMealResponseWrap.getData();
        Integer time = voiceMeal.getTime();
        Integer regionId = voiceMeal.getRegionId();
        info.setRegionId(regionId);
        info.setVoiceMealId(voiceMeal.getId());
        this.save(info);
        //新增语音时长
        deviceVoiceDurationService.addBalance(dto.getDeviceTag(), new BigDecimal(time), regionId, voiceMeal.getTimeLength(), Boolean.FALSE);
        return ResponseWrap.instance().initHttpCode(HttpStatus.OK, "添加成功");
    }

    /**
     * 添加语音购买记录
     *
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public VoiceBuyInfo addBuyInfo(AddVoiceDTO dto) {
        VoiceBuyInfo info = new VoiceBuyInfo();
        BeanUtils.copyProperties(dto, info);
        //查询语音包套餐
        ResponseWrap<VoiceMeal> voiceMealResponseWrap = remoteVoiceMealApi.getMealById(dto.getVoiceMealId());
        if (HttpStatus.OK.value() != voiceMealResponseWrap.getCode().intValue()) {
            throw new NotFoundException("语音包信息不存在！");
        }
        VoiceMeal voiceMeal = voiceMealResponseWrap.getData();
        Integer regionId = voiceMeal.getRegionId();
        info.setRegionId(regionId);
        info.setVoiceMealId(voiceMeal.getId());
        this.save(info);
        return info;
    }

    /**
     * 分页查询语音包购买记录
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<VoiceBuyDetail>> findPage(VoiceBuyInfoPageDTO dto) {
        IPage<VoiceBuyDetail> page = baseMapper.selectVoiceBuyInfoPage(new Page<>(dto.getPageNum(), dto.getPageSize()), dto);
        List<VoiceBuyDetail> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<VoiceBuyDetail>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "分页查询语音购买记录成功！");
        }
        List<Long> mealIds = records.stream().map(VoiceBuyDetail::getVoiceMealId).distinct().collect(Collectors.toList());
        Map<Long, VoiceMeal> voiceMealMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(mealIds)) {
            //查询语音包套餐
            ResponseWrap<List<VoiceMeal>> voiceMealResp = remoteVoiceMealApi.getMealListByIds(new MealIdsDTO(mealIds));
            if (HttpStatus.OK.value() != voiceMealResp.getCode()) {
                return ResponseWrap.<PageVo<VoiceBuyDetail>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询语音包套餐信息失败！");
            }
            List<VoiceMeal> voiceMealList = voiceMealResp.getData();
            if (CollectionUtils.isNotEmpty(voiceMealList)) {
                voiceMealMap = voiceMealList.stream().collect(Collectors.toMap(VoiceMeal::getId, voiceMeal -> voiceMeal));
            }
        }
        //获取优惠劵id
        List<String> couponIds = records.stream().filter(voiceBuyDetail -> StringUtils.isNotBlank(voiceBuyDetail.getActivityIds())).map(VoiceBuyDetail::getActivityIds).distinct().collect(Collectors.toList());
        List<Long> couponIdList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(couponIds)) {
            for (String str : couponIds) {
                List list = JSONArray.parseObject(str, List.class);
                for (Object couponId : list) {
                    couponIdList.add(Long.valueOf(couponId.toString()));
                }
            }
            couponIdList = couponIdList.stream().distinct().collect(Collectors.toList());
        }
        Map<Long, CouponDetailVO> detailListMap = new HashMap<>();
        if (CollectionUtils.isNotEmpty(couponIdList)) {
            //查询活动信息
            CouponIdsAndTypeDTO couponIdsAndTypeDTO = new CouponIdsAndTypeDTO();
            couponIdsAndTypeDTO.setCouponIds(couponIdList);
            couponIdsAndTypeDTO.setCouponType(DeviceResourcesEnum.VOICE.getCode());
            ResponseWrap<List<CouponDetailVO>> detailListByIdsResp = remoteActivityApi.getCouponListByIdsAndType(couponIdsAndTypeDTO);
            if (HttpStatus.OK.value() != detailListByIdsResp.getCode()) {
                return ResponseWrap.<PageVo<VoiceBuyDetail>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询优惠劵信息失败！");
            }
            if (!CollectionUtils.isEmpty(detailListByIdsResp.getData())) {
                detailListMap = detailListByIdsResp.getData().stream().collect(Collectors.toMap(CouponDetailVO::getCouponId, detaiInfoVO -> detaiInfoVO));
            }
        }
        Map<Integer, Region> regionMap = new HashMap<>();
        List<Integer> regionIds = records.stream().map(VoiceBuyDetail::getRegionId).distinct().collect(Collectors.toList());
        if (CollectionUtils.isNotEmpty(regionIds)) {
            //查询区域名称
            ResponseWrap<List<Region>> responseWrap = remoteRegionApi.list(new RegionListDTO(regionIds));
            if (responseWrap.getCode() != HttpStatus.OK.value()) {
                return ResponseWrap.<PageVo<VoiceBuyDetail>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "查询区域信息失败！");
            }
            if (CollectionUtils.isNotEmpty(responseWrap.getData())) {
                regionMap = responseWrap.getData().stream().collect(Collectors.toMap(Region::getId, region -> region));
            }
        }
        Map<Integer, Region> finalRegionMap = regionMap;
        Map<Long, VoiceMeal> finalVoiceMealMap = voiceMealMap;
        Map<Long, CouponDetailVO> finalDetailListMap = detailListMap;
        records.forEach(detail -> {
            VoiceMeal voiceMeal = finalVoiceMealMap.get(detail.getVoiceMealId());
            if (null != voiceMeal) {
                detail.setTime(voiceMeal.getTime());
                detail.setOriginalPrice(voiceMeal.getOriginalPrice());
                detail.setMealActualPrice(voiceMeal.getActualPrice());
                detail.setMealDiscountType(voiceMeal.getDiscountType());
                detail.setMealDiscountDetail(voiceMeal.getDiscountDetail());
            }
            String couponIdStr = detail.getActivityIds();
            if (StringUtils.isNotBlank(couponIdStr)) {
                List<ActivityInfo> infoList = new ArrayList<>();
                List couponIdLists = JSONArray.parseObject(couponIdStr, List.class);
                for (Object couponId : couponIdLists) {
                    CouponDetailVO detaiInfoVO = finalDetailListMap.get(Long.valueOf(couponId.toString()));
                    if (null != detaiInfoVO) {
                        ActivityInfo activityInfo = new ActivityInfo();
                        activityInfo.setDiscountType(detaiInfoVO.getDiscountType());
                        activityInfo.setDiscountDetail(detaiInfoVO.getDiscountDetail());
                        infoList.add(activityInfo);
                    }
                }
                detail.setActivityInfoList(infoList);
            }
            Region region = finalRegionMap.get(detail.getRegionId());
            if (null != region) {
                detail.setRegionName(region.getName());
            }
        });
        return ResponseWrap.<VoiceBuyDetail>instance().coverToPage(page, "分页查询成功！");
    }

    /**
     * 根据套餐id查询语音包购买记录
     *
     * @return
     */
    @Override
    public ResponseWrap<List<VoiceBuyInfo>> getBuyInfoByMealIds(List<Long> mealIds) {
        List<VoiceBuyInfo> voiceBuyInfoList = this.list(Wrappers.<VoiceBuyInfo>lambdaQuery()
                .in(VoiceBuyInfo::getVoiceMealId, mealIds));
        if (CollectionUtils.isEmpty(voiceBuyInfoList)) {
            return ResponseWrap.<List<VoiceBuyInfo>>instance().ok(voiceBuyInfoList, "查询成功！");
        }
        return ResponseWrap.<List<VoiceBuyInfo>>instance().wrap(voiceBuyInfoList, "查询成功！");
    }

    @Override
    public VoiceBuyInfo queryBuyInfoByPayOrderId(Long payOrderId) {
        return this.getOne(Wrappers.<VoiceBuyInfo>lambdaQuery()
                .eq(VoiceBuyInfo::getPayOrderId, payOrderId)
        );
    }
}
