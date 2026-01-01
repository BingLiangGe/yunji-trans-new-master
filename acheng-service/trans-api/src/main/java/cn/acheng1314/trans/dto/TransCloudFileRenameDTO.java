package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class TransCloudFileRenameDTO {

    @NotBlank(message = "文件ID不能为空")
    private String fileId;

    @NotBlank(message = "文件名不能为空")
    private String fileName;
}
