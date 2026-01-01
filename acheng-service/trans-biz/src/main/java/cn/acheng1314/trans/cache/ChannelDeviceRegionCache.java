package cn.acheng1314.trans.cache;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.stream.Collectors;


/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/20 13:48
 */
@Slf4j
@Component
public class ChannelDeviceRegionCache {

    @Autowired
    private RemoteDeviceApi deviceApi;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    public void init() {
        String redisKey = RedisPrefixKey.regionChannelKey();

        //查询数据
        ResponseWrap<List<Region>> allList = remoteRegionApi.getAllList();
        List<Region> data = allList.getData();
        //分组数据
        Map<Integer, List<Region>> collect = data.stream().collect(Collectors.groupingBy(Region::getId));
        Map<String, String> redisData = new HashMap<>();
        //遍历转换
        collect.forEach((regionId, v) -> {
            List<Integer> channelIds = JSON.parseArray(v.get(0).getChannels()).stream().map(item -> Integer.parseInt(item.toString())).collect(Collectors.toList());
            if (!CollectionUtils.isEmpty(channelIds)) {
                redisData.put(regionId.toString(), JSON.toJSONString(channelIds));
            }
        });
        redisTemplate.delete(redisKey);
        redisTemplate.opsForHash().putAll(redisKey, redisData);

        //在对应服务的增删改时会同步修改redis
        //缓存设备类型id以及对应名称
        redisTemplate.delete(RedisPrefixKey.deviceTypeNameCacheKey());
        cacheDeviceType();

        //缓存渠道id以及对应名称
        redisTemplate.delete(RedisPrefixKey.regionNameCacheKey());
        cacheRegionName();
    }

    /**
     * 缓存修改
     *
     * @param regionId 渠道id
     */
    public void regionChannelUpdate(Integer regionId, List<Integer> channelIds) {
        //如果传入了空的channelId,是否存在缓存，如果存在则删除缓存
        String redisKey = RedisPrefixKey.regionChannelKey();
        if (CollectionUtils.isEmpty(channelIds)) {
            redisTemplate.opsForHash().delete(redisKey, regionId.toString());
            return;
        }
        redisTemplate.opsForHash().put(redisKey, regionId.toString(), JSON.toJSONString(channelIds));
    }

    /**
     * 根据渠道id获取对应的绑定翻译通道枚举列表
     *
     * @param deviceTag 翻译设备号
     * @return
     */
    public List<TranslatorNameEnum> getChannels(String deviceTag) {

        Integer regionId = getRegionId(deviceTag);

        //从缓存中获取绑定的翻译通道
        String redisKey = RedisPrefixKey.regionChannelKey();
        Object obj = Optional.ofNullable(redisTemplate.opsForHash().get(redisKey, regionId.toString()))
                .orElseGet(() -> {
                    ResponseWrap<Region> regionResponseWrap = remoteRegionApi.getRegion(GetRegionDTO.builder().regionId(regionId).build());
                    Region region = regionResponseWrap.getData();
                    List<Integer> translators = JSON.parseArray(region.getChannels()).stream().map(item -> Integer.parseInt(item.toString())).collect(Collectors.toList());
                    redisTemplate.opsForHash().put(redisKey, regionId.toString(), JSON.toJSONString(translators));
                    return translators;
                });

        JSONArray jsonArray = JSONArray.parseArray(obj.toString());
        return jsonArray.stream().map(item -> channelCache.getChannel(Integer.parseInt(item.toString()))).collect(Collectors.toList());
    }

    /**
     * 根据deviceTag获取翻译通道id
     *
     * @param deviceTag 翻译设备号
     * @return
     */
    private Integer getRegionId(String deviceTag) {
        String mapKey = RedisPrefixKey.deviceRegionMapKey();
        //尝试从缓存中获取数据
        Object o = Optional.ofNullable(redisTemplate.opsForHash().get(mapKey, deviceTag))
                .orElseGet(() -> {
                    //如果获取不到查一次库，并且加入进缓存中，便于下次查询
                    Device device = deviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(deviceTag).build()).getData();
                    redisTemplate.opsForHash().put(mapKey, deviceTag, device.getRegionId());
                    return device.getRegionId();
                });
        return Integer.parseInt(o.toString());
    }

    /**
     * 设备类型id对应名称
     */
    private void cacheDeviceType() {
        List<DeviceType> data = remoteDeviceTypeApi.getAllList().getData();
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
//        Map<Integer, String> map = data.stream().collect(Collectors.toMap(DeviceType::getId, DeviceType::getName, (k1, k2) -> k1));
        Map<String, String> map = new HashMap<>();
        data.stream().forEach(d->{
            map.put(String.valueOf(d.getId()),d.getName());
        });
        redisTemplate.opsForHash().putAll(RedisPrefixKey.deviceTypeNameCacheKey(), map);
    }

    /**
     * 根据id获取设备类型
     * @param deviceTypeIds id集合
     * @return
     */
    public String getDeviceTypeName(List<Object> deviceTypeIds) {
        if (CollectionUtils.isEmpty(deviceTypeIds)) {
            return null;
        }
        return listCoverString(redisTemplate.opsForHash().multiGet(RedisPrefixKey.deviceTypeNameCacheKey(), deviceTypeIds));
    }

    /**
     * 渠道类型id对应名称
     */
    private void cacheRegionName() {
        List<Region> data = remoteRegionApi.getAllList().getData();
        if (CollectionUtils.isEmpty(data)) {
            return;
        }
//        Map<Integer, String> regionNameMap = data.stream().collect(Collectors.toMap(Region::getId, Region::getName, (k1, k2) -> k1));
        Map<String,String> regionNameMap=new HashMap<>();
        data.stream().forEach(d ->{
            regionNameMap.put(String.valueOf(d.getId()),d.getName());
        });

        redisTemplate.opsForHash().putAll(RedisPrefixKey.regionNameCacheKey(), regionNameMap);
    }

    /**
     * 根据id获取渠道名称
     * @param regionId
     * @return
     */
    public String getRegionName(String regionId) {
        if (StringUtils.isEmpty(regionId)) {
            return null;
        }
        return (String) redisTemplate.opsForHash().get(RedisPrefixKey.regionNameCacheKey(), regionId);
    }

    private String listCoverString(List<Object> names){
        String typeName = "";
        for (int i = 0; i < names.size(); i++) {
            if (i == 0) {
                typeName = names.get(i).toString();
                continue;
            }
            typeName = typeName.concat(",").concat(names.get(i).toString());
        }
        return typeName;
    }
}
