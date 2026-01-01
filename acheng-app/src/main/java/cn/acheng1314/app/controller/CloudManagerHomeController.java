package cn.acheng1314.app.controller;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.vo.CloudManagerHomeVO;
import cn.acheng1314.device.dto.CloudManagerComponentQueryDTO;
import cn.acheng1314.device.entity.CloudManagerComponent;
import cn.acheng1314.device.enums.ComponentType;
import cn.acheng1314.device.feign.RemoteCloudManagerComponentApi;
import cn.acheng1314.device.vo.CloudManagerComponentVO;
import cn.acheng1314.operator.dto.CloudManagerBannerQueryDTO;
import cn.acheng1314.operator.entity.CloudManagerBanner;
import cn.acheng1314.operator.feign.RemoteCloudManagerBannerApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.util.CollectionUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@RestController
@RequestMapping("cloud/manager/home")
public class CloudManagerHomeController {

    @Autowired
    private RemoteCloudManagerBannerApi remoteCloudManagerBannerApi;

    @Autowired
    private RemoteCloudManagerComponentApi remoteCloudManagerComponentApi;

    @PostMapping("list/banner")
    public ResponseWrap<List<CloudManagerBanner>> bannerList(@RequestBody CloudManagerBannerQueryDTO dto) {
        return remoteCloudManagerBannerApi.query(dto);
    }

    @PostMapping("component")
    public ResponseWrap<CloudManagerHomeVO> component(@RequestBody CloudManagerComponentQueryDTO dto) {
        ResponseWrap<List<CloudManagerComponentVO>> componentResponse = remoteCloudManagerComponentApi.list(dto);
        if (!Objects.equals(componentResponse.getCode(), HttpStatus.OK.value())) {
            return ResponseWrap.<CloudManagerHomeVO>instance().initHttpCode(HttpStatus.BAD_REQUEST, componentResponse.getMsg());
        }
        List<CloudManagerComponentVO> components = componentResponse.getData();
        Map<Integer, List<CloudManagerComponentVO>> map = components.stream().collect(Collectors.groupingBy(CloudManagerComponentVO::getType));
        CloudManagerHomeVO cloudManagerHomeVO = new CloudManagerHomeVO();
        cloudManagerHomeVO.setDeviceServer(map.get(ComponentType.DEVICE_SERVER.getKey()));
        cloudManagerHomeVO.setDeviceFunction(map.get(ComponentType.DEVICE_FUNCTION.getKey()));
        return ResponseWrap.<CloudManagerHomeVO>instance().ok(cloudManagerHomeVO);
    }
}
