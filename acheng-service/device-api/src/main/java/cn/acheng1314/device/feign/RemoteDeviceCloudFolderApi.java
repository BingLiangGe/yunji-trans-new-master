package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceCloudFolderQueryDTO;
import cn.acheng1314.device.dto.DeviceCloudFolderRenameDTO;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.vo.DeviceCloudFolderVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import javax.validation.Valid;

/**
 * 网盘目录配置
 */
@FeignClient(contextId = "remoteDeviceCloudFolderApi", value = "acheng-device")
public interface RemoteDeviceCloudFolderApi {

    @PostMapping("device/cloud/folder/rename")
    ResponseWrap<Void> rename(@RequestBody DeviceCloudFolderRenameDTO dto);

    @PostMapping("device/cloud/folder/del")
    ResponseWrap<Void> del(@RequestBody DeviceCloudFolderRenameDTO dto);

    @PostMapping("device/cloud/folder/getFolder")
    ResponseWrap<PageVo<DeviceCloudFolderVO>> getFolder(@RequestBody @Valid DeviceCloudFolderQueryDTO dto);

    @PostMapping("device/cloud/folder/getByFileId")
    ResponseWrap<DeviceCloudFolder> getByFileId(@RequestBody DeviceCloudFolderQueryDTO dto);

    @PostMapping("device/cloud/folder/getByFolderId")
    ResponseWrap<DeviceCloudFolder> getByFolderId(@RequestBody DeviceCloudFolderQueryDTO dto);

    @PostMapping("device/cloud/folder/nextLevelFile")
    ResponseWrap<PageVo<DeviceCloudFile>> nextLevelFile(@RequestBody DeviceCloudFolderQueryDTO dto);
}
