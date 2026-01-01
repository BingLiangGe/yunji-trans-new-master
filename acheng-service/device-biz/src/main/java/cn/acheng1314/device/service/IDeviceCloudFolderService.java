package cn.acheng1314.device.service;

import cn.acheng1314.device.dto.DeviceCLoudFileBatchDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderBatchDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderRenameDTO;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.trans.dto.DeviceCloudFolderDelDTO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IDeviceCloudFolderService extends IService<DeviceCloudFolder> {

    /**
     * 同步文件
     *
     * @param dto
     */
    DeviceCloudFolder syncFile(DeviceCloudFolderDTO dto);

    void rename(DeviceCloudFolderRenameDTO dto);

    void del(DeviceCloudFolderRenameDTO dto);

    DeviceCloudFolder saveTransFile(DeviceCloudFolderDTO dto);

    void removeTransFile(DeviceCloudFolderDelDTO dto);

    void saveBatch(DeviceCLoudFileBatchDTO dto);

}
