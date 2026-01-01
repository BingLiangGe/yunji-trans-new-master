package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.StringUtils;
import cn.acheng1314.data.utils.DistributedRedisLock;
import cn.acheng1314.device.constant.RedisCacheConstant;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.factory.DeviceCloudFileFactory;
import cn.acheng1314.device.service.IDeviceCloudFileService;
import cn.acheng1314.device.service.IDeviceCloudFolderService;
import cn.acheng1314.device.service.IDeviceService;
import cn.acheng1314.device.service.IDeviceTypeService;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import cn.acheng1314.trans.enums.DefaultUseStatusEnum;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.houbb.heaven.util.lang.StringUtil;
import com.github.houbb.heaven.util.util.CollectionUtil;
import org.dom4j.DocumentException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;


@RestController
@RequestMapping("/device/cloud/file")
public class DeviceCloudFileController {

    @Autowired
    private IDeviceCloudFileService deviceCloudFileService;

    @Autowired
    private IDeviceCloudFolderService deviceCloudFolderService;

    @Autowired
    private IDeviceTypeService deviceTypeService;

    @RequestMapping("test")
    public void test() {
        deviceCloudFileService.invoke(null);
    }

    @Autowired
    private DistributedRedisLock lock;

    @Autowired
    private DeviceCloudFileFactory deviceCloudFileFactory;

    @Autowired
    private IDeviceService deviceService;

    /**
     * 同步普通文件
     *
     * @param dto
     * @return
     */
    @PostMapping("/sync")
    public ResponseWrap<DeviceCloudFolder> sync(@RequestBody DeviceCloudFileInvokeDTO dto) {
        //TODO 网盘扣除余额

        String nickName = dto.getNickName();
        if (StringUtils.isEmpty(nickName)) {
            nickName = dto.getName();
        }

        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));

        if (null == device){
            return ResponseWrap.<DeviceCloudFolder>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备信息不存在");
        }

        int version = deviceCloudFileService.getMaxVersion(dto.getUserId());

        DeviceCloudFile deviceCloudFile = new DeviceCloudFile();
        BeanUtils.copyProperties(dto, deviceCloudFile);
        deviceCloudFile.setFileId(SnowFlake.nextId() + "");
        deviceCloudFile.setVersion(version);
        deviceCloudFile.setUserId(dto.getUserId());
        deviceCloudFile.setNickName(nickName);
        deviceCloudFile.setClassify(dto.getClassify());
        deviceCloudFile.setRegionId(device.getRegionId());
        deviceCloudFileService.save(deviceCloudFile);

        lock.release(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + dto.getUserId());

        return ResponseWrap.<DeviceCloudFolder>instance().ok(deviceCloudFolderService.syncFile(DeviceCloudFolderDTO
                .builder()
                .nickName(nickName)
                .classify(dto.getClassify())
                .deviceTag(dto.getDeviceTag())
                .businessType(dto.getBusinessType())
                .fileId(deviceCloudFile.getFileId())
                .resource(dto.getResource())
                .fileName(dto.getName())
                .size(dto.getSize())
                .userId(dto.getUserId())
                .createTime(dto.getCreateTime())
                .build()));
    }

    /**
     * 同步异步转写文件
     *
     * @param dto
     * @return
     */
    @PostMapping("/sync/transFile")
    public ResponseWrap<DeviceCloudFolder> syncTransFile(@RequestBody DeviceCloudFileInvokeDTO dto) {

        Device device = deviceService.getOne(Wrappers.<Device>lambdaQuery().eq(Device::getTag, dto.getDeviceTag()));

        if (null == device){
            return ResponseWrap.<DeviceCloudFolder>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备信息不存在");
        }

        int version = deviceCloudFileService.getMaxVersion(dto.getUserId());

        DeviceCloudFile deviceCloudFile = new DeviceCloudFile();
        deviceCloudFile.setFileId(SnowFlake.nextId() + "");
        BeanUtils.copyProperties(dto, deviceCloudFile);
        deviceCloudFile.setVersion(version);
        deviceCloudFile.setRegionId(device.getRegionId());
        deviceCloudFileService.save(deviceCloudFile);

        lock.release(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + dto.getUserId());

        return ResponseWrap.<DeviceCloudFolder>instance().ok(deviceCloudFolderService.saveTransFile(DeviceCloudFolderDTO
                .builder()
                .deviceTag(dto.getDeviceTag())
                .businessType(dto.getBusinessType())
                .fileId(deviceCloudFile.getFileId())
                .resource(dto.getResource())
                .fileName(dto.getName())
                .size(dto.getSize())
                .userId(dto.getUserId())
                .folderId(dto.getFolderId())
                .asyncFileType(dto.getFileType())
                .createTime(dto.getCreateTime())
                .build()));
    }

    @PostMapping("/page")
    public ResponseWrap<PageVo<DeviceCloudFile>> page(@RequestBody DeviceCloudFilePageDTO dto) {
        return ResponseWrap.<DeviceCloudFile>instance().coverToPage(deviceCloudFileService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers
                .<DeviceCloudFile>lambdaQuery()
                .eq(DeviceCloudFile::getIsDel, DefaultUseStatusEnum.FALSE.getStatus())
                .eq(!Objects.equals(null, dto.getRegionId()), DeviceCloudFile::getRegionId, dto.getRegionId())
                .eq(StringUtil.isNotBlank(dto.getBusinessType()), DeviceCloudFile::getBusinessType, dto.getBusinessType())
                .like(StringUtil.isNotBlank(dto.getNickName()), DeviceCloudFile::getNickName, dto.getNickName())
                .eq(StringUtil.isNotBlank(dto.getClassify()), DeviceCloudFile::getClassify, dto.getClassify())
                .eq(StringUtil.isNotBlank(dto.getDeviceTag()), DeviceCloudFile::getDeviceTag, dto.getDeviceTag())
                .eq(DeviceCloudFile::getUserId, dto.getUserId())));
    }

    @PostMapping("/getByFolderId/{folderId}")
    public ResponseWrap<DeviceCloudFile> getByFolderId(@PathVariable("folderId") String folderId) {
        DeviceCloudFolder folder = deviceCloudFolderService.getById(folderId);
        return ResponseWrap.<DeviceCloudFile>instance().ok(deviceCloudFileService.getById(folder.getFileId()));
    }

    /**
     * 删除单个文件
     *
     * @param dto
     * @return
     */
    @PostMapping("/del")
    public ResponseWrap<Void> del(@RequestBody DeviceCloudFileDelDTO dto) {
        //TODO 网盘余额退回
        return deviceCloudFileService.removeFile(dto);
    }

    /**
     * 删除文件夹
     *
     * @return
     */
    @PostMapping("delFolder")
    public ResponseWrap<Void> delFolder(@RequestBody DeviceCloudFileFolderDTO dto) {
        return deviceCloudFileService.removeFolder(dto);
    }

    @PostMapping("rename")
    public ResponseWrap<Void> rename(@RequestBody DeviceCloudFileRenameDTO dto) {
        deviceCloudFileService.rename(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("renameByFolder")
    public ResponseWrap<Void> renameByFolder(@RequestBody DeviceCloudFileRenameByFolderDTO dto) {
        return deviceCloudFileService.renameByFolderId(dto);
    }

    @PostMapping("addBatch")
    public ResponseWrap<Void> addBatch(@RequestBody DeviceCLoudFileBatchDTO dto) {
        int version = deviceCloudFileService.getMaxVersion(dto.getUserId());

        List<DeviceCloudFile> files = dto.getFiles();
        if (CollectionUtil.isNotEmpty(files)) {
            for (DeviceCloudFile file : files) {
                file.setVersion(version);
            }
        }
        deviceCloudFileService.saveBatch(files);
        deviceCloudFolderService.saveBatch(dto);
        lock.release(RedisCacheConstant.CLOUD_FILE_LOCK_CACHE + dto.getUserId());
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("getJSONFile")
    public ResponseWrap<List<DeviceCloudFile>> getJSONFile(@RequestBody DeviceCloudFileJSONDTO dto) {
        List<DeviceCloudFile> list = deviceCloudFileService.list(Wrappers.<DeviceCloudFile>lambdaQuery()
                .eq(DeviceCloudFile::getBusinessType, dto.getBusinessType())
                .eq(DeviceCloudFile::getUserId, dto.getUserId())
                .eq(DeviceCloudFile::getDeviceTag, dto.getDeviceTag())
//                .eq(DeviceCloudFile::getIsDel, DefaultUseStatusEnum.FALSE.getStatus())
                .gt(DeviceCloudFile::getVersion, dto.getVersion()));
        return ResponseWrap.<DeviceCloudFile>instance().list(list);
    }


    /**
     * 生成分享链接
     *
     * @param dto
     * @return
     */
    @PostMapping("getFileIds")
    public ResponseWrap<DeviceCloudFile2VO> getFileIds(@RequestBody AppShareDTO dto) throws DocumentException {
        return ResponseWrap.<DeviceCloudFile2VO>instance().ok(deviceCloudFileFactory.getService(dto.getBusinessType()).getFileIds(dto));
    }

    /**
     * 下载文件
     *
     * @param dto
     * @return
     */
    @PostMapping("download")
    public ResponseWrap<String> download(@RequestBody AppShareDTO dto) throws DocumentException {
        return ResponseWrap.<String>instance().ok(deviceCloudFileFactory.getService(dto.getBusinessType()).download(dto));
    }

    @PostMapping("updateTaskNo")
    public ResponseWrap<Void> updateTaskNo(@RequestBody CloudFileUpdateTaskDTO dto){
        deviceCloudFileService.update(Wrappers.<DeviceCloudFile>lambdaUpdate()
                .set(DeviceCloudFile::getTaskNo, dto.getTaskNo())
                .eq(DeviceCloudFile::getFileId, dto.getFileId()));
        return ResponseWrap.<Void>instance().ok();
    }
}
