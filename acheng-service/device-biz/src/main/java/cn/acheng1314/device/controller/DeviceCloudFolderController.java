package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceCloudFolderDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderQueryDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderRenameDTO;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.enums.DeviceCloudFileTypeEnum;
import cn.acheng1314.device.enums.DeviceCloudFolderDefaultEnum;
import cn.acheng1314.device.enums.DeviceCloudFolderEnum;
import cn.acheng1314.device.service.IDeviceCloudFileService;
import cn.acheng1314.device.service.IDeviceCloudFolderService;
import cn.acheng1314.device.vo.DeviceCloudFolderVO;
import cn.acheng1314.trans.dto.DeviceCloudFolderDelDTO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RequestMapping("device/cloud/folder")
@RestController
public class DeviceCloudFolderController {

    @Autowired
    private IDeviceCloudFolderService deviceCloudFolderService;

    @Autowired
    private IDeviceCloudFileService deviceCloudFileService;

    @PostMapping("/syncFile")
    public ResponseWrap<Void> syncFile(@RequestBody DeviceCloudFolderDTO dto) {
        deviceCloudFolderService.syncFile(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("/getFolder")
    public ResponseWrap<PageVo<DeviceCloudFolderVO>> getFolder(@RequestBody @Valid DeviceCloudFolderQueryDTO dto) {

        if (StringUtils.isEmpty(dto.getParentId())) {
            dto.setParentId(DeviceCloudFolderDefaultEnum.INDEX.name());
        }

        IPage<DeviceCloudFolderVO> page = deviceCloudFolderService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getParentId, dto.getParentId())
                .eq(DeviceCloudFolder::getIsDel, Boolean.FALSE)
                .eq(DeviceCloudFolder::getUserId, dto.getUserId())
                .eq(DeviceCloudFolder::getRegionId, dto.getRegionId())
                .orderByDesc(DeviceCloudFolder::getCreateTime))
                .convert(folder -> {
                    DeviceCloudFolderVO folderVO = new DeviceCloudFolderVO();
                    folderVO.setCreateTime(folder.getCreateTime());
                    folderVO.setParentId(folder.getParentId());
                    folderVO.setId(folder.getId());
                    folderVO.setName(folder.getName());
                    folderVO.setNickName(folder.getNickName());
                    folderVO.setImgUrl(folder.getImgUrl());
                    folderVO.setSize(folder.getSize());
                    folderVO.setType(folder.getType());
                    folderVO.setFileId(folder.getFileId());
                    folderVO.setResource(folder.getResource());
                    folderVO.setBusinessType(folder.getCode());
                    if (folder.getType().equals(DeviceCloudFolderEnum.FILE.getCode())) {
                        DeviceCloudFile file = deviceCloudFileService.getById(folder.getFileId());
                        if (file != null) {
                            folderVO.setFromId(file.getFromId());
                            folderVO.setToId(file.getToId());
                            folderVO.setFileUrl(file.getVoiceUrl());
                            folderVO.setBusinessType(file.getBusinessType());
                            folderVO.setTaskNo(file.getTaskNo());
                        }
                    }

                    return folderVO;
                });
        return ResponseWrap.<DeviceCloudFolderVO>instance().coverToPage(page);
    }

    /**
     * 获取下下级目录文件
     * @param dto
     * @return
     */
    @PostMapping("nextLevelFile")
    public ResponseWrap<PageVo<DeviceCloudFile>> nextLevelFile(@RequestBody DeviceCloudFolderQueryDTO dto){
        List<DeviceCloudFolder> list = deviceCloudFolderService.list(Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getParentId, dto.getParentId())
                .eq(DeviceCloudFolder::getIsDel, Boolean.FALSE)
                .eq(DeviceCloudFolder::getUserId, dto.getUserId())
                .orderByDesc(DeviceCloudFolder::getCreateTime)
        );
        if (CollectionUtils.isEmpty(list)){
            return ResponseWrap.<PageVo<DeviceCloudFile>>instance().ok();
        }
        List<String> folderIds = list.stream().map(DeviceCloudFolder::getId).filter(StringUtils::isNotEmpty).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(folderIds)){
            return ResponseWrap.<PageVo<DeviceCloudFile>>instance().ok();
        }
        //根据业务文件夹获取文件文件夹
        List<DeviceCloudFolder> folders = deviceCloudFolderService.list(Wrappers.<DeviceCloudFolder>lambdaQuery()
                .eq(DeviceCloudFolder::getIsDel, Boolean.FALSE)
                .in(DeviceCloudFolder::getParentId, folderIds));
        if (CollectionUtils.isEmpty(folders)){
            return ResponseWrap.<PageVo<DeviceCloudFile>>instance().ok();
        }
        List<String> fileIds = folders.stream().map(DeviceCloudFolder::getFileId).filter(StringUtils::isNotEmpty).collect(Collectors.toList());
        if (CollectionUtils.isEmpty(fileIds)){
            return ResponseWrap.<PageVo<DeviceCloudFile>>instance().ok();
        }
        //根据业务文件夹获取文件
        IPage<DeviceCloudFile> page = deviceCloudFileService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DeviceCloudFile>lambdaQuery()
                        .eq(DeviceCloudFile::getIsDel, Boolean.FALSE)
                        .eq(DeviceCloudFile::getClassify, DeviceCloudFileTypeEnum.VOICE.name())
                        .in(DeviceCloudFile::getFileId, fileIds)
                        .orderByDesc(DeviceCloudFile::getCreateTime));
        return ResponseWrap.<DeviceCloudFile>instance().coverToPage(page);
    }

    @PostMapping("/rename")
    public ResponseWrap<Void> rename(@RequestBody DeviceCloudFolderRenameDTO dto) {
        deviceCloudFolderService.rename(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 单文件删除
     *
     * @param dto
     * @return
     */
    @PostMapping("/del")
    public ResponseWrap<Void> del(@RequestBody DeviceCloudFolderRenameDTO dto) {
        deviceCloudFolderService.del(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 删除文件夹
     *
     * @param dto
     * @return
     */
    @PostMapping("/removeByFolderId")
    public ResponseWrap<Void> removeByFolderId(@RequestBody DeviceCloudFolderDelDTO dto) {

        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 保存录音转写子文件
     *
     * @param dto
     * @return
     */
    @PostMapping("/sync/transFile")
    public ResponseWrap<Void> syncTransFile(@RequestBody DeviceCloudFolderDTO dto) {
        deviceCloudFolderService.saveTransFile(dto);
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("/getByFileId")
    public ResponseWrap<DeviceCloudFolder> getByFileId(@RequestBody DeviceCloudFolderQueryDTO dto) {
        return ResponseWrap.<DeviceCloudFolder>instance().ok(deviceCloudFolderService.getOne(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getFileId, dto.getFileId())));
    }

    @PostMapping("/getByFolderId")
    public ResponseWrap<DeviceCloudFolder> getByFolderId(@RequestBody DeviceCloudFolderQueryDTO dto){
        return ResponseWrap.<DeviceCloudFolder>instance().ok(deviceCloudFolderService.getOne(Wrappers.<DeviceCloudFolder>lambdaQuery().eq(DeviceCloudFolder::getId, dto.getFolderId())));
    }
}
