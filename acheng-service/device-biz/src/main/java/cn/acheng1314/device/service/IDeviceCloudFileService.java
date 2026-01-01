package cn.acheng1314.device.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.DeviceCloudFile;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDeviceCloudFileService extends IService<DeviceCloudFile> {

    ResponseWrap invoke(DeviceCloudFileInvokeDTO dto);

    ResponseWrap<Void> removeFile(DeviceCloudFileDelDTO dto);

    ResponseWrap<Void> rename(DeviceCloudFileRenameDTO dto);

    ResponseWrap<Void> renameByFolderId(DeviceCloudFileRenameByFolderDTO dto);

    ResponseWrap<Void> removeFolder(DeviceCloudFileFolderDTO dto);

    int getMaxVersion(String userId);
}
