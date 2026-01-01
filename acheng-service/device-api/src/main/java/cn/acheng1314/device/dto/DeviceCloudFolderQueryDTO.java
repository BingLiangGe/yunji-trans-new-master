package cn.acheng1314.device.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

@Data
public class DeviceCloudFolderQueryDTO {

    @NotNull(message = "分页大小不能为空")
    private Long pageSize;

    @NotNull(message = "当前页不能为空")
    private Long pageNum;

    @NotNull(message = "用户不能为空")
    private String userId;

    private String parentId;

    private String folderId;

    private String fileId;

    private Integer regionId;
}
