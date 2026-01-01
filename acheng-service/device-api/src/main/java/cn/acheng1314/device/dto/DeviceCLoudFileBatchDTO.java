package cn.acheng1314.device.dto;

import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DeviceCLoudFileBatchDTO {

    private String userId;

    private List<DeviceCloudFile> files;

    private List<DeviceCloudFolder> folders;
}
