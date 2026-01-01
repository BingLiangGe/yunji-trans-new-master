package cn.acheng1314.operator.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.feign.RemoteDeviceCloudFileApi;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.operator.config.ShareTemplate;
import cn.acheng1314.operator.constant.RedisCacheConstant;
import cn.acheng1314.operator.entity.AppShare;
import cn.acheng1314.operator.mapper.AppShareMapper;
import cn.acheng1314.operator.service.IAppShareService;
import cn.acheng1314.user.dto.CloudManagerUserDTO;
import cn.acheng1314.user.entity.CloudManagerUser;
import cn.acheng1314.user.feign.RemoteCloudManagerUserApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;

@Service("appShareService")
public class AppShareServiceImpl extends ServiceImpl<AppShareMapper, AppShare> implements IAppShareService {

    @Autowired
    private RemoteDeviceCloudFileApi remoteDeviceCloudFileApi;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @Autowired
    private RemoteCloudManagerUserApi remoteCloudManagerUserApi;

    @Autowired
    private ShareTemplate shareTemplate;

    @Override
    public AppShare createShare(AppShareDTO dto) {

        CloudManagerUserDTO userDTO = new CloudManagerUserDTO();
        userDTO.setId(dto.getUserId());
        CloudManagerUser user = remoteCloudManagerUserApi.getById(userDTO).getData();
        if (null == user) {
            throw new BusinessException("用户信息不存在");
        }

        ResponseWrap<DeviceCloudFile2VO> fileIds = remoteDeviceCloudFileApi.getFileIds(dto);
        if (HttpStatus.OK.value() != fileIds.getCode()) {
            throw new BusinessException("文件或文件夹不存在！");
        }
        DeviceCloudFile2VO data = fileIds.getData();

        AppShare appShare = new AppShare();
        appShare.setAppType("wechat");
        appShare.setBusinessType(dto.getBusinessType());
        AppSystemCodeEnum codeEnum = AppSystemCodeEnum.getByName(dto.getBusinessType());
        if (null == codeEnum) {
            throw new BusinessException("业务类型不存在");
        }
        appShare.setDetail(String.format(shareTemplate.getDesc(), user.getUsername(), codeEnum.getValue()));
        appShare.setId(SnowFlake.nextId() + "");
        appShare.setShareUrl(String.format(shareTemplate.getUrl(), codeEnum.name(), appShare.getId()));
        appShare.setTitle(data.getTitle());
        appShare.setUserId(dto.getUserId());
        //保存分享到redis 30分钟过期
        redisTemplate.opsForValue().set(RedisCacheConstant.SHARE_CACHE_PREFIX.concat(appShare.getId()), JSONObject.toJSONString(data.getDeviceCloudFileVOS()), 30 * 60L, TimeUnit.SECONDS);
        this.save(appShare);
        return appShare;
    }

    @Override
    public ArrayList<DeviceCloudFileVO> getFile(String shareId) {
        String result = redisTemplate.opsForValue().get(RedisCacheConstant.SHARE_CACHE_PREFIX.concat(shareId));
        return JSONObject.parseObject(result, ArrayList.class);
    }
}
