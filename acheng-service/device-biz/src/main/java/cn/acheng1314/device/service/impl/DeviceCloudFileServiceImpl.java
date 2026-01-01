package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.data.utils.DistributedRedisLock;
import cn.acheng1314.device.constant.RedisCacheConstant;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.mapper.DeviceCloudFileMapper;
import cn.acheng1314.device.service.IDeviceCloudFileService;
import cn.acheng1314.device.service.IDeviceCloudFolderService;
import cn.acheng1314.device.service.IDeviceSkydriveBalanceService;
import cn.acheng1314.trans.dto.DeviceCloudFolderDelDTO;
import cn.acheng1314.trans.enums.DefaultUseStatusEnum;
import cn.acheng1314.trans.enums.TransAsyncFileTypeEnum;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service("deviceCloudFileService")
@Transactional
public class DeviceCloudFileServiceImpl extends ServiceImpl<DeviceCloudFileMapper, DeviceCloudFile> implements IDeviceCloudFileService {

    @Autowired
    private IDeviceSkydriveBalanceService deviceSkydriveBalanceService;

    @Autowired
    private IDeviceCloudFolderService deviceCloudFolderService;

    @Autowired
    private DeviceCloudFileMapper deviceCloudFileMapper;

    @Autowired
    private DistributedRedisLock lock;

//    private RemoteTran

    @Override
    public ResponseWrap invoke(DeviceCloudFileInvokeDTO dto) {
        ArrayList<DeviceCloudFile> deviceCloudFiles = new ArrayList<>();
//
//        for (int i = 0; i < 10; i++) {
//            DeviceCloudFile file = new DeviceCloudFile();
//            file.setId(SnowFlake.nextId()+"");
//            file.setBusinessType(AppSystemCodeEnum.TRANS_RECORD.name());
//            file.setDeviceTag("30");
//            file.setFileType(DeviceCloudFileTypeEnum.OTHER.name());
//            file.setVoiceUrl("www.baidu.com");
//            file.setFromId(1);
//            file.setToId(2);
//            file.setSize(BigDecimal.TEN);
//            file.setTime(BigDecimal.ZERO);
//            file.setName("测试一下");
//            deviceCloudFiles.add(file);
//        }
//        deviceCloudFileMapper.saveByVersion(deviceCloudFiles);
        return null;
    }

    @Override
    @Transactional
    public ResponseWrap<Void> removeFile(DeviceCloudFileDelDTO dto) {

        DeviceCloudFolder cloudFolder = deviceCloudFolderService.getOne(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getFileId, dto.getFileId()));
        if (null == cloudFolder){
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "文件不存在");
        }

        int version = getMaxVersion(dto.getUserId());
        this.update(Wrappers.<DeviceCloudFile>lambdaUpdate()
                .eq(DeviceCloudFile::getFileId, dto.getFileId())
                .set(DeviceCloudFile::getVersion, version)
                .set(DeviceCloudFile::getIsDel, DefaultUseStatusEnum.TRUE.getStatus()));

        deviceCloudFolderService.del(DeviceCloudFolderRenameDTO.builder()
                .id(cloudFolder.getId())
//                .userId(cloudFolder.getUserId())
                .build());

        lock.release(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + dto.getUserId());

        return ResponseWrap.<Void>instance().ok();
    }

    @Override
    public ResponseWrap<Void> rename(DeviceCloudFileRenameDTO dto) {

        int version = getMaxVersion(dto.getUserId());

        DeviceCloudFile deviceCloudFile = this.getById(dto.getFileId());
        if (null == deviceCloudFile) {
            throw new BusinessException("记录不存在");
        }

        this.update(Wrappers.<DeviceCloudFile>lambdaUpdate().eq(DeviceCloudFile::getFileId, dto.getFileId())
                .set(DeviceCloudFile::getVersion, version)
                .set(DeviceCloudFile::getNickName, dto.getName()));

        deviceCloudFolderService.update(Wrappers.<DeviceCloudFolder>lambdaUpdate().eq(DeviceCloudFolder::getFileId, dto.getFileId()).set(DeviceCloudFolder::getName, dto.getName()));
        lock.release(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + dto.getUserId());
        return ResponseWrap.<Void>instance().ok();
    }

    @Override
    public ResponseWrap<Void> renameByFolderId(DeviceCloudFileRenameByFolderDTO dto) {

        List<DeviceCloudFolder> list = deviceCloudFolderService.list(Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getParentId, dto.getFolderId()));

        int version = getMaxVersion(dto.getUserId());
        if (CollectionUtils.isEmpty(list)){
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "文件夹不存在");
        }
        List<String> fileIds = list.stream().map(DeviceCloudFolder::getFileId).collect(Collectors.toList());

        this.update(Wrappers.<DeviceCloudFile>lambdaUpdate()
                .in(DeviceCloudFile::getFileId, fileIds)
                .eq(DeviceCloudFile::getClassify, TransAsyncFileTypeEnum.VOICE.name())
                .set(DeviceCloudFile::getVersion, version)
                .set(DeviceCloudFile::getNickName, dto.getName()));

        lock.release(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + dto.getUserId());
        return ResponseWrap.<Void>instance().ok();
    }

    @Override
    public ResponseWrap<Void> removeFolder(DeviceCloudFileFolderDTO dto) {
        if (StringUtils.isEmpty(dto.getFolderId())){
            return ResponseWrap.<Void>instance().ok();
        }

        int version = getMaxVersion(dto.getUserId());

        deviceCloudFolderService.removeTransFile(DeviceCloudFolderDelDTO.builder()
                .userId(dto.getUserId())
                .folderId(dto.getFolderId()).build());
        List<DeviceCloudFolder> list = deviceCloudFolderService.list(Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getId, dto.getFolderId())
                .or()
                .eq(DeviceCloudFolder::getParentId, dto.getFolderId()));
        if (!CollectionUtils.isEmpty(list)) {
            List<String> fileIds = list.stream().map(DeviceCloudFolder::getFileId).collect(Collectors.toList());
            this.update(Wrappers.<DeviceCloudFile>lambdaUpdate()
                    .in(DeviceCloudFile::getFileId, fileIds)
                    .set(DeviceCloudFile::getIsDel, DefaultUseStatusEnum.TRUE.getStatus())
                    .set(DeviceCloudFile::getVersion, version));
        }

        lock.release(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + dto.getUserId());
        return ResponseWrap.<Void>instance().ok();
    }

    public int getMaxVersion(String userId) {
        boolean acquire = lock.acquire(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + userId);
        if (!acquire) {
            throw new BusinessException("业务繁忙，请稍后");
        }
        DeviceCloudFile maxVersion = this.getOne(Wrappers.<DeviceCloudFile>lambdaQuery().eq(DeviceCloudFile::getUserId, userId).orderByDesc(DeviceCloudFile::getVersion).last("limit 1"));

        //默认数据版本号为1
        int version = 1;
        if (null != maxVersion) version = maxVersion.getVersion() + 1;
        return version;
    }
}
