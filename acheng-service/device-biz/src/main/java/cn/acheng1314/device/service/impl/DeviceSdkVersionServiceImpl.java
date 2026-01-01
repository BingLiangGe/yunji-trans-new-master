package cn.acheng1314.device.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.util.AesKeyGender;
import acheng1314.cn.util.DynamicCodeUtil;
import cn.acheng1314.device.entity.DeviceSdkVersion;
import cn.acheng1314.device.mapper.DeviceSdkVersionMapper;
import cn.acheng1314.device.service.IDeviceSdkVersionService;
import cn.acheng1314.device.vo.DeviceSdkVersionPageVO;
import cn.acheng1314.device.vo.DeviceSdkVersionVO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;


/**
 * 已激活设备，用户设备
 */
@Service("deviceSdkVersionService")
@Slf4j
public class DeviceSdkVersionServiceImpl extends ServiceImpl<DeviceSdkVersionMapper, DeviceSdkVersion> implements IDeviceSdkVersionService {

    @Override
    public void addVersion(String version, Integer regionId) {
        DeviceSdkVersion deviceSdkVersion = new DeviceSdkVersion();
        deviceSdkVersion.setVersion(version);
        DynamicCodeUtil.KeyGroups make = DynamicCodeUtil.make(5);
        deviceSdkVersion.setVKey(make.getKey());
        deviceSdkVersion.setKeyLocationGroup(JSON.toJSONString(make.getKeyLocationGroup()));
        deviceSdkVersion.setAesGroup(JSON.toJSONString(AesKeyGender.make(5)));
        this.save(deviceSdkVersion);
    }

    @Override
    public void updateVersion(Integer id) {
        DeviceSdkVersion deviceSdkVersion = new DeviceSdkVersion();
        deviceSdkVersion.setId(id);
        DynamicCodeUtil.KeyGroups make = DynamicCodeUtil.make(5);
        deviceSdkVersion.setVKey(make.getKey());
        deviceSdkVersion.setKeyLocationGroup(JSON.toJSONString(make.getKeyLocationGroup()));
        deviceSdkVersion.setAesGroup(JSON.toJSONString(AesKeyGender.make(5)));
        this.updateById(deviceSdkVersion);
    }

    @Override
    public DeviceSdkVersionVO getByVersion(String version, Integer regionId) {
        DeviceSdkVersion sdkVersion = this.getOne(Wrappers.<DeviceSdkVersion>lambdaQuery().eq(DeviceSdkVersion::getVersion, version).eq(DeviceSdkVersion::getRegionId, regionId));
        if (null == sdkVersion) return null;
        DeviceSdkVersionVO vo = new DeviceSdkVersionVO();
        vo.setId(sdkVersion.getId());
        vo.setCreateTime(sdkVersion.getCreateTime());
        vo.setUpdateTime(sdkVersion.getUpdateTime());
        vo.setVersion(sdkVersion.getVersion());
        vo.setKey(sdkVersion.getVKey());
        List<JSONObject> aesGroup = JSON.parseArray(sdkVersion.getAesGroup(), String.class)
                .stream()
                .map(JSON::parseObject)
                .collect(Collectors.toList());
        vo.setAesGroup(aesGroup);
        vo.setKeyLocationGroup(JSON.parseArray(sdkVersion.getKeyLocationGroup(), Integer[].class));
        return vo;
    }

    @Override
    public PageVo<DeviceSdkVersionPageVO> page(Integer pageNum, Integer pageSize) {
        IPage<DeviceSdkVersionPageVO> page = this.page(new Page<>(pageNum, pageSize),
                Wrappers.<DeviceSdkVersion>lambdaQuery().orderByDesc(DeviceSdkVersion::getId)
        ).convert(mapper -> {
            DeviceSdkVersionPageVO vo = new DeviceSdkVersionPageVO();
            vo.setId(mapper.getId());
            vo.setRegionId(mapper.getRegionId());
            vo.setVersion(mapper.getVersion());
            vo.setCreateTime(mapper.getCreateTime());
            vo.setUpdateTime(mapper.getUpdateTime());
            return vo;
        });
        return PageVo.convert(page);
    }
}
