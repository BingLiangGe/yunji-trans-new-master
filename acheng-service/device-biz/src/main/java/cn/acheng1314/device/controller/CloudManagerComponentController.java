package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.config.DefaultRegion;
import cn.acheng1314.device.dto.CloudManagerComponentAddDTO;
import cn.acheng1314.device.dto.CloudManagerComponentQueryDTO;
import cn.acheng1314.device.dto.DeviceServeOrAbilityPageDTO;
import cn.acheng1314.device.dto.DeviceServicePageDTO;
import cn.acheng1314.device.entity.CloudManagerComponent;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceAbility;
import cn.acheng1314.device.entity.DeviceServe;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.service.ICloudManagerComponentService;
import cn.acheng1314.device.service.IDeviceAbilityService;
import cn.acheng1314.device.service.IDeviceServeService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.vo.CloudManagerComponentServiceVO;
import cn.acheng1314.device.vo.CloudManagerComponentVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.google.common.collect.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("cloud/manager/component")
public class CloudManagerComponentController {

    @Autowired
    private ICloudManagerComponentService cloudManagerComponentService;

    @Autowired
    private IDeviceServeService deviceServeService;

    @Autowired
    private IDeviceAbilityService deviceAbilityService;

    @Autowired
    private IDeviceService deviceService;

    @Autowired
    private DefaultRegion defaultRegion;

    @PostMapping("list")
    public ResponseWrap<List<CloudManagerComponentVO>> list(@RequestBody CloudManagerComponentQueryDTO dto) {
        return cloudManagerComponentService.queryList(dto);
    }

    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody CloudManagerComponentAddDTO dto) {
        cloudManagerComponentService.save(dto.getCloudManagerComponent());
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("routList")
    public ResponseWrap<List<AppSystemCodeEnum>> routList() {
        List<AppSystemCodeEnum> appSystemCodeEnums = Lists.newArrayList(AppSystemCodeEnum.values());
        return ResponseWrap.<List<AppSystemCodeEnum>>instance().ok(appSystemCodeEnums);
    }

    /**
     * 获取设备渠道服务列表
     *
     * @param dto
     * @return
     */
    @PostMapping("getPage")
    public ResponseWrap<Page<CloudManagerComponentServiceVO>> getPage(@RequestBody DeviceServicePageDTO dto) {
        return ResponseWrap.<Page<CloudManagerComponentServiceVO>>instance().ok(cloudManagerComponentService.getDeviceServicePage(dto));
    }

    /**
     * 增加型号渠道服务配置
     *
     * @param cloudManagerComponent
     * @return
     */
    @PostMapping("addInfo")
    public ResponseWrap<Void> addInfo(@RequestBody CloudManagerComponent cloudManagerComponent) {
        cloudManagerComponentService.saveOrUpdate(cloudManagerComponent);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 获取设备服务列表
     *
     * @param dto
     * @return
     */
    @PostMapping("getDeviceServePage")
    public ResponseWrap<IPage<DeviceServe>> getDeviceServePage(@RequestBody DeviceServeOrAbilityPageDTO dto) {
        return ResponseWrap.<IPage<DeviceServe>>instance().ok(deviceServeService.getDeviceServicePage(dto));
    }

    /**
     * 获取设备能力列表
     *
     * @param dto
     * @return
     */
    @PostMapping("getAbilityPage")
    public ResponseWrap<IPage<DeviceAbility>> getAbilityPage(@RequestBody DeviceServeOrAbilityPageDTO dto) {
        return ResponseWrap.<IPage<DeviceAbility>>instance().ok(deviceAbilityService.getDeviceServicePage(dto));
    }

    /**
     * 根据routTag获取详情
     *
     * @param routTags
     * @return
     */
    @PostMapping("getByRoutTag")
    public ResponseWrap<List<CloudManagerComponent>> getByRoutTag(@RequestBody List<String> routTags) {
        return ResponseWrap.<List<CloudManagerComponent>>instance().ok(cloudManagerComponentService
                .list(Wrappers.<CloudManagerComponent>lambdaQuery()
                        .in(CloudManagerComponent::getRoutTag, routTags)));
    }

    @GetMapping("/getAll/{deviceTag}")
    public ResponseWrap<List<CloudManagerComponentVO>> getAll(@PathVariable("deviceTag") String deviceTag) {
        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, deviceTag));
        Integer regionId = defaultRegion.getRegionId();
        if (null != device) {
            regionId = device.getRegionId();
        }
        List<CloudManagerComponent> components = cloudManagerComponentService.list(Wrappers.<CloudManagerComponent>lambdaQuery()
                .groupBy(CloudManagerComponent::getRoutTag)
                .eq(CloudManagerComponent::getRegionId, regionId));
        if (CollectionUtils.isEmpty(components)) {
            return ResponseWrap.<List<CloudManagerComponentVO>>instance().ok();
        }
        List<CloudManagerComponentVO> result = new ArrayList<>();
        components.forEach(component -> result.add(JSONObject.parseObject(JSONObject.toJSONString(components), CloudManagerComponentVO.class)));
        return ResponseWrap.<List<CloudManagerComponentVO>>instance().ok(result);
    }
}
