package cn.acheng1314.multimedia.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.multimedia.dto.DeviceResourceDTO;
import cn.acheng1314.multimedia.mapper.DeviceVideoMapper;
import cn.acheng1314.multimedia.model.DeviceResource;
import cn.acheng1314.multimedia.service.IDeviceResourceService;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class DeviceResourceServiceImpl extends ServiceImpl<DeviceVideoMapper, DeviceResource> implements IDeviceResourceService {

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Override
    public ResponseWrap<PageVo<DeviceResource>> pageList(DeviceResourceDTO dto) {
        IPage<DeviceResource> pages = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DeviceResource>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getRegionId()), DeviceResource::getRegionId, dto.getRegionId())
                        .eq(!Objects.equals(dto.getType(), null), DeviceResource::getType, dto.getType())
                        .eq(!Objects.equals(dto.getResourceStatus(), null), DeviceResource::getResourceStatus, dto.getResourceStatus())
                        .orderByDesc(DeviceResource::getSort));
        return ResponseWrap.<DeviceResource>instance().coverToPage(pages, "查询成功");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<Void> add(DeviceResourceDTO dto) {
        Region region = getRegionById(dto);
        DeviceResource deviceVideo = JSONObject.parseObject(JSONObject.toJSONString(dto), DeviceResource.class);
        deviceVideo.setRegionName(region.getName());
        boolean save = this.save(deviceVideo);
        if (save){
            return ResponseWrap.<Void>instance().ok();
        }
        throw new ValidFailedException("添加失败");
    }

    @Override
    @SneakyThrows
    public ResponseWrap<Void> del(DeviceResourceDTO dto) {
        boolean remove = this.removeById(dto.getId());
        if (remove){
            return ResponseWrap.<Void>instance().ok();
        }
        throw new ValidFailedException("删除失败");
    }

    @SneakyThrows
    @Override
    public ResponseWrap<Void> edit(DeviceResourceDTO dto) {
        Region region = getRegionById(dto);
        DeviceResource deviceVideo = JSONObject.parseObject(JSONObject.toJSONString(dto), DeviceResource.class);
        deviceVideo.setRegionName(region.getName());
        boolean status = this.update(Wrappers.<DeviceResource>lambdaUpdate()
                        .set(StringUtils.isNotBlank(dto.getTitle()), DeviceResource::getTitle, dto.getTitle())
                        .set(StringUtils.isNotBlank(dto.getUrl()), DeviceResource::getUrl, dto.getUrl())
                        .set(StringUtils.isNotBlank(dto.getDepict()), DeviceResource::getDepict, dto.getDepict())
                        .set(!Objects.equals(dto.getType(), null), DeviceResource::getType, dto.getType())
                        .set(!Objects.equals(dto.getRegionId(), null), DeviceResource::getRegionId, dto.getRegionId())
                        .set(!Objects.equals(dto.getRegionId(), null), DeviceResource::getRegionName, deviceVideo.getRegionName())
                        .set(!Objects.equals(dto.getSort(), null), DeviceResource::getSort, deviceVideo.getSort())
                        .eq(DeviceResource::getId, dto.getId()));
        if (status){
            return ResponseWrap.<Void>instance().ok();
        }
        throw new ValidFailedException("修改失败");
    }

    @SneakyThrows
    private Region getRegionById(DeviceResourceDTO dto){
        GetRegionDTO build = GetRegionDTO.builder().regionId(Integer.parseInt(dto.getRegionId())).build();
        Region region = remoteRegionApi.getRegion(build).getData();
        if (null == region){
            throw new ValidFailedException("对应渠道不存在");
        }
        return region;
    }


}
