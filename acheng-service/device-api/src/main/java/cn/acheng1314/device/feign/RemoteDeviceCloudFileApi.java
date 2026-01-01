package cn.acheng1314.device.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.vo.DeviceCloudFile2VO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@FeignClient(contextId = "remoteDeviceCloudFileApi", value = "acheng-device")
public interface RemoteDeviceCloudFileApi {

    @PostMapping("/device/cloud/file/sync")
    ResponseWrap<DeviceCloudFolder> sync(@RequestBody DeviceCloudFileInvokeDTO dto);

    @PostMapping("/device/cloud/file/page")
    ResponseWrap<PageVo<DeviceCloudFile>> page(@RequestBody DeviceCloudFilePageDTO dto);

    @PostMapping("/device/cloud/file/del")
    ResponseWrap<Void> del(@RequestBody DeviceCloudFileDelDTO dto);

    @PostMapping("/device/cloud/file/sync/transFile")
    ResponseWrap<DeviceCloudFolder> syncTransFile(@RequestBody DeviceCloudFileInvokeDTO dto);

    @PostMapping("/device/cloud/file/rename")
    ResponseWrap<Void> rename(@RequestBody DeviceCloudFileRenameDTO dto);

    @PostMapping("/device/cloud/file/getByFolderId/{folderId}")
    ResponseWrap<DeviceCloudFile> getByFolderId(@PathVariable("folderId") String folderId);

    @PostMapping("/device/cloud/file/addBatch")
    ResponseWrap<Void> addBatch(@RequestBody DeviceCLoudFileBatchDTO dto);

    @PostMapping("/device/cloud/file/getJSONFile")
    ResponseWrap<List<DeviceCloudFile>> getJSONFile(@RequestBody DeviceCloudFileJSONDTO dto);

    @PostMapping("/device/cloud/file/delFolder")
    ResponseWrap<Void> delFolder(@RequestBody DeviceCloudFileFolderDTO dto);

    @PostMapping("/device/cloud/file/renameByFolder")
    ResponseWrap<Void> renameByFolder(@RequestBody DeviceCloudFileRenameByFolderDTO dto);

    @PostMapping("/device/cloud/file/getFileIds")
    ResponseWrap<DeviceCloudFile2VO> getFileIds(@RequestBody AppShareDTO dto);

    @PostMapping("/device/cloud/file/download")
    ResponseWrap<String> downloadText(@RequestBody AppShareDTO dto);

    @PostMapping("/device/cloud/file/updateTaskNo")
    ResponseWrap<Void> updateTaskNo(@RequestBody CloudFileUpdateTaskDTO dto);
}
