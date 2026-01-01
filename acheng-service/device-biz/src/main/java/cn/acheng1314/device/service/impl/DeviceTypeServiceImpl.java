package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.config.RedisPrefixKey;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceType;
import cn.acheng1314.device.mapper.DeviceTypeMapper;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.service.IDeviceTypeService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("deviceTypeService")
@Slf4j
public class DeviceTypeServiceImpl extends ServiceImpl<DeviceTypeMapper, DeviceType> implements IDeviceTypeService {

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Override
    public ResponseWrap<PageVo<DeviceType>> getListByPage(DeviceTypeListDTO dto) {
        //分页查询条件构造
        Page<DeviceType> selectPage = new Page<>(dto.getPageNum(), dto.getPageSize());

        //分页查询
        IPage<DeviceType> resultPage = page(selectPage,
                Wrappers.<DeviceType>lambdaQuery()
                        .like(StringUtils.isNotBlank(dto.getName()), DeviceType::getName, dto.getName())
        );

        return ResponseWrap.<DeviceType>instance().coverToPage(resultPage, "设备类型列表查询成功！");
    }

    @Override
    public ResponseWrap<Boolean> add(DeviceTypeDTO dto) {
        DeviceType object = JSONObject.parseObject(JSONObject.toJSONString(dto), DeviceType.class);

        try {
            boolean update = save(object);
            if (update) {
                redisTemplate.opsForHash().put(RedisPrefixKey.DEVICE_TYPE_NAME_CACHE, object.getId(), object.getName());
                return ResponseWrap.<Boolean>instance().ok(Boolean.TRUE, "添加设备类型成功！");
            } else {
                throw new Exception("设备类型重复或其他错误！");
            }
        } catch (Exception e) {
            log.error("设备类型 -> 设备类型添加失败！", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备类型重复或其他错误！");
        }
    }

    @Override
    public ResponseWrap<Boolean> updateDeviceType(DeviceTypeDTO dto) {
        DeviceType object = JSONObject.parseObject(JSONObject.toJSONString(dto), DeviceType.class);
        boolean update = Boolean.FALSE;
        try {
            update = updateById(object);
            if (update) {
                redisTemplate.opsForHash().delete(RedisPrefixKey.DEVICE_TYPE_NAME_CACHE);
                redisTemplate.opsForHash().put(RedisPrefixKey.DEVICE_TYPE_NAME_CACHE, object.getId(),dto.getName());
                return ResponseWrap.<Boolean>instance().ok(Boolean.TRUE, "修改设备类型成功！");
            }
        } catch (Exception e) {
            log.error("设备类型 -> 设备类型修改失败！", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.INTERNAL_SERVER_ERROR, "设备类型修改失败！");
        }

        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备类型不存在或其他错误！");
    }

    @Override
    public ResponseWrap<Boolean> delDeviceType(DelDeviceTypeDTO dto) {
        //检查设备类型下面有无对应设备
        int count = deviceService.count(Wrappers.<Device>lambdaQuery().in(Device::getDeviceTypeId, dto.getIds()));
        if (count > 0) {
            log.info("设备服务 -> 删除设备类型失败，该设备类型下有设备{}个。", count);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除设备类型失败，该类型下有设备存在!");
        }

        Boolean removeTag = null;
        //删除设备，批量删除
        try {
            if (dto.getIds().size() > 1) {
                removeTag = this.remove(Wrappers.<DeviceType>lambdaUpdate().in(DeviceType::getId, dto.getIds()));
            } else {
                //单个删除
                removeTag = this.remove(Wrappers.<DeviceType>lambdaUpdate().eq(DeviceType::getId, dto.getIds().get(0)));
            }

            if (removeTag) {
                redisTemplate.opsForHash().delete(RedisPrefixKey.DEVICE_TYPE_NAME_CACHE, dto.getIds());
                return ResponseWrap.<Boolean>instance().wrap(true, "删除设备类型成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 删除设备类型失败！", e);
        }

        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除设备类型失败！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<DeviceType> getDeviceTypeByTag(DoDeviceTypeDTO dto) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));
        if (null == device) {
            throw new NotFoundException("未找到该设备！");
        }
        DeviceType deviceType = getById(device.getDeviceTypeId());
        if (null == deviceType) {
            throw new ValidFailedException("未找到该设备类型！请检查！");
        }
        return ResponseWrap.<DeviceType>instance().wrap(deviceType, "查询设备类型成功");
    }

    /**
     * 根据类型id查询所有类型数据
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<List<DeviceType>> getDeviceTypeByTypeIds(GetDeviceTypeDTO dto) {
        List<Integer> ids = dto.getIds();
        List<DeviceType> list = this.list(Wrappers.<DeviceType>lambdaQuery().in(DeviceType::getId, ids));
        if (CollectionUtils.isEmpty(list)) {
            return ResponseWrap.<List<DeviceType>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "类型id不正确");
        }
        Map<Integer, List<DeviceType>> collect = list.stream().collect(Collectors.groupingBy(DeviceType::getId));

        List<Integer> notInTypeId = ids.stream().filter(id -> null == collect.get(id)).collect(Collectors.toList());
        if(!CollectionUtils.isEmpty(notInTypeId)) {
            return ResponseWrap.<List<DeviceType>>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSONObject.toJSONString(notInTypeId) + ",设备类型不存在");
        }
        return ResponseWrap.<List<DeviceType>>instance().wrap(list,"查询成功！");
    }

}
