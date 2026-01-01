package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.util.SnowFlake;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.*;
import cn.acheng1314.device.enums.AppSystemCodeEnum;
import cn.acheng1314.device.enums.ComponentType;
import cn.acheng1314.device.enums.DeviceCloudFolderDefaultEnum;
import cn.acheng1314.device.enums.DeviceCloudFolderEnum;
import cn.acheng1314.device.mapper.DeviceCloudFolderMapper;
import cn.acheng1314.device.service.*;
import cn.acheng1314.trans.dto.DeviceCloudFolderDelDTO;
import cn.acheng1314.trans.enums.DefaultUseStatusEnum;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.houbb.heaven.util.lang.StringUtil;
import com.github.houbb.heaven.util.secrect.Md5Util;
import com.github.houbb.heaven.util.util.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service("deviceCloudFolderService")
public class DeviceCloudFolderServiceImpl extends ServiceImpl<DeviceCloudFolderMapper, DeviceCloudFolder> implements IDeviceCloudFolderService {

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @Autowired
    private ICloudManagerComponentService cloudManagerComponentService;

    @Autowired
    private IDeviceCloudFileService deviceCloudFileService;

    @Autowired
    private IDeviceService deviceService;

    @Override
    @Transactional
    public DeviceCloudFolder syncFile(DeviceCloudFolderDTO dto) {
        String fileKey = getFileKey(dto.getFileName());

        Map<String, DeviceCloudFolder> folders = checkFolder(dto);
        if (CollectionUtils.isEmpty(folders)) {
            log.info("同步网盘失败，请求参数{}:", dto);
            throw new BusinessException("同步网盘失败");
        }
        DeviceCloudFolder businessFolder = folders.get(fileKey);
        //理论上不为空
        if (null == businessFolder) {
            throw new ValidFailedException("文件夹未知错误");
        }
        return saveFolder(dto, fileKey, null,
                DeviceCloudFolderEnum.FILE, businessFolder.getId(), dto.getFileName(), dto.getNickName(), dto.getCreateTime(), businessFolder.getRegionId());
    }

    @Override
    public void rename(DeviceCloudFolderRenameDTO dto) {
        String name = dto.getName();
        String fileKey = getFileKey(name);

        DeviceCloudFolder cloudFolder = getOne(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getId, dto.getId()));
        if (null == cloudFolder) {
            throw new BusinessException("文件记录不存在");
        }

        this.update(Wrappers.<DeviceCloudFolder>lambdaUpdate()
                .eq(DeviceCloudFolder::getId, dto.getId())
                .set(DeviceCloudFolder::getCode, fileKey)
                .set(DeviceCloudFolder::getName, dto.getName()));
    }

    @Override
    @Transactional
    public void del(DeviceCloudFolderRenameDTO dto) {

        DeviceCloudFolder cloudFolder = getOne(Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getIsDel, Boolean.FALSE)
                .eq(DeviceCloudFolder::getId, dto.getId()));
        if (null == cloudFolder) {
            throw new BusinessException("文件记录不存在");
        }

        List<DeviceCloudFolder> deviceCloudFolders = list(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getUserId, cloudFolder.getUserId()));
        Map<String, DeviceCloudFolder> son = deviceCloudFolders.stream().filter(item -> cloudFolder.getParentId().equals(item.getParentId())).collect(Collectors.toMap(DeviceCloudFolder::getId, a -> a));

        //递归寻找上级，修改大小
        List<DeviceCloudFolder> result = new LinkedList<>();
        getParent(deviceCloudFolders, cloudFolder.getParentId(), result);
        DeviceCloudFolder father = null;
        for (DeviceCloudFolder deviceCloudFolder : result) {
            deviceCloudFolder.setSize(deviceCloudFolder.getSize().subtract(cloudFolder.getSize()));

            //判断该文件夹是否只有一个文件，如果是则删除文件夹
            if (deviceCloudFolder.getId().equals(cloudFolder.getParentId()) && son.size() <= 1) {
                father = deviceCloudFolder;
            }
        }
        this.updateBatchById(result);

        if (father != null) {
            father.setIsDel(DefaultUseStatusEnum.TRUE.getStatus());
            this.updateById(father);
        }

        cloudFolder.setIsDel(DefaultUseStatusEnum.TRUE.getStatus());
        this.updateById(cloudFolder);
    }

    @Override
    public DeviceCloudFolder saveTransFile(DeviceCloudFolderDTO dto) {
        String fileKey = getFileKey(dto.getFileName());

        List<DeviceCloudFolder> deviceCloudFolders = list(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getUserId, dto.getUserId()));

        //递归寻找上级，修改大小
        List<DeviceCloudFolder> result = new LinkedList<>();
        getParent(deviceCloudFolders, dto.getFolderId(), result);
        for (DeviceCloudFolder deviceCloudFolder : result) {
            deviceCloudFolder.setSize(deviceCloudFolder.getSize().add(dto.getSize()));
        }

        DeviceCloudFolder cloudFolder = saveFolder(dto, fileKey, null,
                DeviceCloudFolderEnum.FILE, dto.getFolderId(), dto.getFileName(), dto.getNickName(), dto.getCreateTime(), result.get(0).getRegionId());

        this.updateBatchById(result);
        return cloudFolder;
    }

    @Override
    @Transactional
    public void removeTransFile(DeviceCloudFolderDelDTO dto) {
        DeviceCloudFolder deviceCloudFolder = this.getById(dto.getFolderId());

        if (null == deviceCloudFolder) {
            return;
        }

        List<DeviceCloudFolder> deviceCloudFolders = this.list(Wrappers.<DeviceCloudFolder>lambdaQuery()
//                .eq(DeviceCloudFolder::getType, DeviceCloudFolderEnum.FOLDER.getCode())
                .eq(DeviceCloudFolder::getUserId, dto.getUserId()));

        Map<Integer, List<DeviceCloudFolder>> foldersMap = deviceCloudFolders.stream().collect(Collectors.groupingBy(DeviceCloudFolder::getType));

        List<DeviceCloudFolder> folders = foldersMap.get(DeviceCloudFolderEnum.FOLDER.getCode());

//        List<DeviceCloudFolder> files = foldersMap.get(DeviceCloudFolderEnum.FILE.getCode());

        //递归寻找上级，修改大小
        List<DeviceCloudFolder> result = new LinkedList<>();
        getParent(folders, dto.getFolderId(), result);
        for (DeviceCloudFolder cloudFolder : result) {
            cloudFolder.setSize(cloudFolder.getSize().subtract(deviceCloudFolder.getSize()));
        }
        this.updateBatchById(result);

        //移除文件夹以及文件下的文件 只一级
        this.update(Wrappers.<DeviceCloudFolder>lambdaUpdate()
                .set(DeviceCloudFolder::getIsDel, Boolean.TRUE)
                .eq(DeviceCloudFolder::getParentId, dto.getFolderId())
                .or()
                .eq(DeviceCloudFolder::getId, dto.getFolderId()));


    }

    @Override
    public void saveBatch(DeviceCLoudFileBatchDTO dto) {
        List<DeviceCloudFolder> folders = dto.getFolders();
        if (CollectionUtil.isEmpty(folders)) {
            return;
        }
        for (DeviceCloudFolder folder : folders) {
            folder.setCode(getFileKey(folder.getName()));
        }
        List<DeviceCloudFolder> cloudFolders = this.list(Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getRegionId, folders.get(0).getRegionId())
                .eq(DeviceCloudFolder::getType, DeviceCloudFolderEnum.FOLDER.getCode())
                .eq(DeviceCloudFolder::getUserId, dto.getUserId()));
        BigDecimal size = folders.stream().map(DeviceCloudFolder::getSize).reduce(BigDecimal::add).get();

        List<DeviceCloudFolder> parentFolders = new ArrayList<>();
        getParent(cloudFolders, folders.get(0).getParentId(), parentFolders);
        for (DeviceCloudFolder parentFolder : parentFolders) {
            parentFolder.setSize(parentFolder.getSize().add(size));
        }
        updateBatchById(parentFolders);
        this.saveBatch(folders);
    }

    private void getParent(List<DeviceCloudFolder> folders, String parentId, List<DeviceCloudFolder> result) {
        if (CollectionUtil.isEmpty(folders)) {
            return;
        }
        //递归寻找上级
        for (DeviceCloudFolder folder : folders) {
            if (folder.getId().equals(parentId)) {
                result.add(folder);
                getParent(folders, folder.getParentId(), result);
            }
        }
    }

    private Map<String, DeviceCloudFolder> checkFolder(DeviceCloudFolderDTO dto) {

        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));

        if (null == device) {
            throw new BusinessException("设备信息不存在");
        }

        List<DeviceCloudFolder> list = this.list(Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getType, DeviceCloudFolderEnum.FOLDER.getCode())
                .eq(DeviceCloudFolder::getRegionId, device.getRegionId())
                .eq(DeviceCloudFolder::getUserId, dto.getUserId()));

        DeviceType deviceType = deviceTypeService.getDeviceTypeByTag(DoDeviceTypeDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();

        if (null == deviceType) {
            throw new BusinessException("设备类型不存在");
        }

        CloudManagerComponent managerComponent = getComponent(dto, deviceType, device);

        //如果没有文件，初始化文件夹目录
        if (CollectionUtils.isEmpty(list)) {
            return initFolder(dto);
        }

        Map<String, DeviceCloudFolder> result = list.stream().collect(Collectors.toMap(DeviceCloudFolder::getCode, a -> a));

        //如果顶级目录不存在 初始化文件夹
        DeviceCloudFolder typeFolder = result.get(deviceType.getCode());
        if (null == typeFolder) {
            return initFolder(dto);
        }

        typeFolder.setSize(typeFolder.getSize().add(dto.getSize()));

        AppSystemCodeEnum systemCodeEnum = AppSystemCodeEnum.getByName(dto.getBusinessType());
        if (null == systemCodeEnum) {
            throw new BusinessException("该服务不存在");
        }

        //创建业务类型文件夹
        DeviceCloudFolder businessFolder = result.get(systemCodeEnum.name());
        if (businessFolder == null) {
            businessFolder = saveFolder(dto, systemCodeEnum.name(), managerComponent.getImgUrl(), DeviceCloudFolderEnum.FOLDER, typeFolder.getId(), systemCodeEnum.getValue(), systemCodeEnum.getValue(), dto.getCreateTime(), typeFolder.getRegionId());
            result.put(businessFolder.getCode(), businessFolder);
        }
        businessFolder.setSize(businessFolder.getSize().add(dto.getSize()));

        //创建文件类型文件夹
        String fileKey = getFileKey(dto.getFileName());
        DeviceCloudFolder fileFolder = result.get(fileKey);
        if (null == fileFolder) {
            fileFolder = saveFolder(dto, fileKey, null,
                    DeviceCloudFolderEnum.FOLDER, businessFolder.getId(), dto.getFileName(), dto.getNickName(), dto.getCreateTime(), businessFolder.getRegionId());
            result.put(fileKey, fileFolder);
        }
        fileFolder.setSize(fileFolder.getSize().add(dto.getSize()));

        //更新文件夹大小
        updateBatchById(list);

        return result;
    }

    private Map<String, DeviceCloudFolder> initFolder(DeviceCloudFolderDTO dto) {

        Map<String, DeviceCloudFolder> folderMap = new HashMap<>();

        DeviceType deviceType = deviceTypeService.getDeviceTypeByTag(DoDeviceTypeDTO.builder().deviceTag(dto.getDeviceTag()).build()).getData();

        if (deviceType == null) {
            throw new BusinessException("获取设备类型失败");
        }

        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));

        if (device == null) {
            throw new BusinessException("设备信息不存在");
        }

        CloudManagerComponent managerComponent = getComponent(dto, deviceType, device);

        //设备类型文件夹
        DeviceCloudFolder deviceTypeFolder = saveFolder(dto, deviceType.getCode(), deviceType.getImgUrl(),
                DeviceCloudFolderEnum.FOLDER, DeviceCloudFolderDefaultEnum.INDEX.name(), deviceType.getName(), deviceType.getName(), dto.getCreateTime(), device.getRegionId());
        folderMap.put(deviceType.getCode(), deviceTypeFolder);

        //业务类型文件夹
        AppSystemCodeEnum systemCodeEnum = AppSystemCodeEnum.getByName(dto.getBusinessType());
        if (null == systemCodeEnum) {
            throw new BusinessException("该服务不存在");
        }
        DeviceCloudFolder businessFolder = saveFolder(dto, systemCodeEnum.name(), managerComponent.getImgUrl(),
                DeviceCloudFolderEnum.FOLDER, deviceTypeFolder.getId(), systemCodeEnum.getValue(), systemCodeEnum.getValue(), dto.getCreateTime(), device.getRegionId());
        folderMap.put(businessFolder.getCode(), businessFolder);

        String fileKey = getFileKey(dto.getFileName());

        //文件类型文件夹
        DeviceCloudFolder fileFolder = saveFolder(dto, fileKey, null,
                DeviceCloudFolderEnum.FOLDER, businessFolder.getId(), dto.getFileName(), dto.getFileName(), dto.getCreateTime(), device.getRegionId());
        folderMap.put(fileKey, fileFolder);

        return folderMap;
    }

    private CloudManagerComponent getComponent(DeviceCloudFolderDTO dto, DeviceType deviceType, Device device) {
        if (null == device) {
            throw new BusinessException("设备信息不存在");
        }
        CloudManagerComponent managerComponent = cloudManagerComponentService.getOne(Wrappers.<CloudManagerComponent>lambdaQuery()
                .eq(CloudManagerComponent::getRoutTag, dto.getBusinessType())
                .eq(CloudManagerComponent::getType, ComponentType.DEVICE_FUNCTION.getKey())
                .eq(CloudManagerComponent::getRegionId, device.getRegionId())
                .eq(CloudManagerComponent::getDeviceTypeId, deviceType.getId()));

        if (null == managerComponent) {
            throw new BusinessException("该服务暂未配置");
        }
        return managerComponent;
    }

    private DeviceCloudFolder saveFolder(DeviceCloudFolderDTO dto, String code, String imgUrl, DeviceCloudFolderEnum folderEnum, String parentId, String fileName, String nickName, LocalDateTime createTime, Integer regionId) {
        if (StringUtil.isBlank(nickName)) {
            nickName = fileName;
        }
        if (null == createTime) {
            createTime = LocalDateTime.now();
        }

        DeviceCloudFolder businessFolder = new DeviceCloudFolder();
        businessFolder.setId(SnowFlake.nextId() + "");
        businessFolder.setDeviceTag(dto.getDeviceTag());
        businessFolder.setName(fileName);
        businessFolder.setNickName(nickName);
        businessFolder.setResource(dto.getResource());
        businessFolder.setParentId(parentId);
        businessFolder.setType(folderEnum.getCode());
        businessFolder.setUserId(dto.getUserId());
        businessFolder.setCode(code);
        businessFolder.setImgUrl(imgUrl);
        businessFolder.setSize(dto.getSize());
        businessFolder.setIsDel(0);
        businessFolder.setRegionId(regionId);
        if (folderEnum == DeviceCloudFolderEnum.FILE) {
            businessFolder.setFileId(dto.getFileId());
        }
        businessFolder.setCreateTime(createTime);
        this.save(businessFolder);
        return businessFolder;
    }

    //文件code使用名称MD5散列，名称移除后缀
    private String getFileKey(String fileName) {
        String fileKey;
        if (fileName.contains(".")) {
            String[] split = fileName.split("\\.");
            fileKey = split[0];
        } else {
            fileKey = fileName;
        }
        return Md5Util.md5(fileKey);
    }

}
