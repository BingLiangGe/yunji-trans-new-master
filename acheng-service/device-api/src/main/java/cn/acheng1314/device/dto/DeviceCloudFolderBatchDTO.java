package cn.acheng1314.device.dto;

import cn.acheng1314.device.entity.DeviceCloudFolder;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class DeviceCloudFolderBatchDTO {

    private String userId;

    private List<DeviceCloudFolder> folders;
}
