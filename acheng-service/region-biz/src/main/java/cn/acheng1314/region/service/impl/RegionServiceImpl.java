package cn.acheng1314.region.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.device.dto.GetDeviceByRegionDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.region.config.RedisPrefixKey;
import cn.acheng1314.region.dto.*;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.mapper.RegionMapper;
import cn.acheng1314.region.service.IRegionService;
import cn.acheng1314.region.vo.RegionVO;
import cn.acheng1314.trans.dto.RegionChannelCacheUpdateDTO;
import cn.acheng1314.trans.feign.RemoteTranslationCacheApi;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("regionService")
@Slf4j
public class RegionServiceImpl extends ServiceImpl<RegionMapper, Region> implements IRegionService {

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RegionMapper regionMapper;

    @Autowired
    private RemoteTranslationCacheApi remoteTranslationCacheApi;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public ResponseWrap<Boolean> delByIds(List<Integer> regionIds) {
        //先检查渠道下面是否有设备和用户，如果有，则不允许删除该渠道

        //设备检查，根据渠道id查询这个渠道下的设备
        ResponseWrap<List<Device>> regionDevice = remoteDeviceApi.getDeviceByRegion(new GetDeviceByRegionDTO(regionIds));
        if (HttpStatus.NOT_FOUND.value() != regionDevice.getCode()) {
            log.info("渠道服务 -> 删除渠道错误，该渠道下有绑定设备！设备为：{}", JSONObject.toJSONString(regionDevice.getData()));
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除渠道错误，该渠道有设备存在！");
        }

        //检查该渠道下面是否有用户存在，有用户则拒绝删除渠道

        Boolean removeResult = null;
        try {
            if (regionIds.size() > 1) {
                //批量删除
                removeResult = this.removeByIds(regionIds);
            } else {
                //单个删除
                removeResult = this.removeById(regionIds.get(0));
            }
            if (!removeResult) {
                throw new Exception("删除渠道错误！");
            }
            redisTemplate.opsForHash().delete(RedisPrefixKey.REGION_NAME_CACHE, regionIds);
        } catch (Exception e) {
            log.info("渠道服务 -> 删除渠道错误!", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道删除失败！");
        }
        regionIds.forEach(regionId -> remoteTranslationCacheApi.regionChannelUpdate(RegionChannelCacheUpdateDTO.builder()
                .regionId(regionId)
                .channelIds(new ArrayList<>())
                .build()
        ));
        return ResponseWrap.<Boolean>instance().wrap(removeResult, "删除渠道成功！");
    }

    @Override
    public ResponseWrap<Boolean> addRegion(RegionDTO dto) {
        Region region = JSONObject.parseObject(JSONObject.toJSONString(dto), Region.class);
        region.setChannels(JSON.toJSONString(dto.getChannelIds()));
        region.setCode(SnowFlake.nextStrId());
        Boolean saveFlag = null;

        try {
            saveFlag = save(region);
            if (!saveFlag) {
                throw new Exception("添加渠道失败！");
            }
            redisTemplate.opsForHash().put(RedisPrefixKey.REGION_NAME_CACHE, region.getId(), region.getName());
        } catch (Exception e) {
            log.error("渠道服务 -> 增加渠道失败！", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道创建失败！或有相同渠道！");
        }
        remoteTranslationCacheApi.regionChannelUpdate(RegionChannelCacheUpdateDTO.builder()
                .regionId(region.getId())
                .channelIds(dto.getChannelIds())
                .build()
        );
        return ResponseWrap.<Boolean>instance().wrap(saveFlag, "创建渠道成功！");
    }

    @Override
    public ResponseWrap<Boolean> updateRegion(RegionUpdateDTO dto) {
        Region region = JSONObject.parseObject(JSONObject.toJSONString(dto), Region.class);
        region.setChannels(JSON.toJSONString(dto.getChannelIds()));
        Boolean updateFlag = null;
        try {
            updateFlag = updateById(region);
            if (!updateFlag) {
                throw new Exception("修改渠道失败！");
            }
            redisTemplate.opsForHash().delete(RedisPrefixKey.REGION_NAME_CACHE, region.getId());
            redisTemplate.opsForHash().put(RedisPrefixKey.REGION_NAME_CACHE, region.getId(), region.getName());
        } catch (Exception e) {
            log.error("渠道服务 -> 修改渠道失败！", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道修改失败！或有相同渠道！");
        }
        remoteTranslationCacheApi.regionChannelUpdate(RegionChannelCacheUpdateDTO.builder()
                .regionId(dto.getId())
                .channelIds(dto.getChannelIds())
                .build()
        );
        return ResponseWrap.<Boolean>instance().wrap(updateFlag, "修改渠道成功！");
    }

    @Override
    public IPage<RegionVO> findPage(RegionPageDTO dto) {
        return regionMapper.selectRegionPage(new Page<>(dto.getPageNum(), dto.getPageSize()), dto);
    }

    @Override
    public ResponseWrap<List<Region>> findList(RegionListDTO dto) {
        List<Integer> regionIds = dto.getIds();
        List<Region> result = new ArrayList<>();
        if (regionIds.size() > 1) {
            //批量查询
            result = list(Wrappers.<Region>lambdaQuery().in(Region::getId, regionIds).orderByDesc(Region::getId));
        } else {
            //单个查询
            Region region = getById(regionIds.get(0));
            result.add(region);
        }
        return ResponseWrap.<List<Region>>instance().wrap(result, "获取渠道列表数据成功！");
    }

    @Override
    public List<Region> getRegionByServiceProviderId(GetRegionByServiceProviderDTO dto) {
        return this.list(Wrappers.<Region>lambdaQuery()
                .in(Region::getServiceProviderId, dto.getServiceProviderIds()));
    }


    @Override
    public ResponseWrap<PageVo<Region>> getRegionPageByServiceProviderId(GetRegionByServiceProviderPageDTO dto) {
        IPage<Region> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<Region>lambdaQuery()
                        .in(Region::getServiceProviderId, dto.getServiceProviderIds())
                        .orderByDesc(Region::getId)
        );
        return ResponseWrap.<Region>instance().coverToPage(page, "获取渠道分页数据成功！");
    }

    @Override
    public ResponseWrap<List<Region>> getReginByIds(RegionListDTO dto) {
        List<Integer> ids = dto.getIds();
        List<Region> list = this.list(Wrappers.<Region>lambdaQuery().in(Region::getId, ids));
        if (CollectionUtils.isEmpty(list)) {
            return ResponseWrap.<List<Region>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "区域信息不正确！");
        }
        Map<Integer, List<Region>> collect = list.stream().collect(Collectors.groupingBy(Region::getId));
        List<Integer> notInId = ids.stream().filter(id -> null == collect.get(id)).collect(Collectors.toList());
        if (!CollectionUtils.isEmpty(notInId)) {
            return ResponseWrap.<List<Region>>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSONObject.toJSONString(notInId) + ",区域信息不存在");
        }
        return ResponseWrap.<List<Region>>instance().wrap(list, "查询成功！");
    }


}
