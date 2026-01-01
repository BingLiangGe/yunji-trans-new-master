package cn.acheng1314.operator.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.operator.dto.CloudManagerBannerQueryDTO;
import cn.acheng1314.operator.entity.CloudManagerBanner;
import cn.acheng1314.operator.mapper.CloudManagerBannerMapper;
import cn.acheng1314.operator.service.ICloudManagerBannerService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Service("cloudManagerBannerService")
public class CloudManagerBannerServiceImpl extends ServiceImpl<CloudManagerBannerMapper, CloudManagerBanner> implements ICloudManagerBannerService {

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Override
    public List<CloudManagerBanner> query(CloudManagerBannerQueryDTO queryDTO) throws ValidFailedException {
        ResponseWrap<Device> deviceByTag = remoteDeviceApi.getDeviceByTag(GetDeviceByTagDTO.builder().deviceTag(queryDTO.getDeviceTag()).build());
        Device device = deviceByTag.getData();
        if (device == null){
            return this.list(Wrappers.<CloudManagerBanner>lambdaQuery()
                    .eq(CloudManagerBanner::getType, queryDTO.getType())
                    .isNull(CloudManagerBanner::getDeviceTypeId)
                    .isNull(CloudManagerBanner::getRegionId)
                    .orderByAsc(CloudManagerBanner::getSort));
        }
        return this.list(Wrappers.<CloudManagerBanner>lambdaQuery()
                .eq(CloudManagerBanner::getDeviceTypeId, device.getDeviceTypeId())
                .eq(CloudManagerBanner::getRegionId, device.getRegionId())
                .eq(CloudManagerBanner::getType, queryDTO.getType())
                .orderByAsc(CloudManagerBanner::getSort));
    }
}
