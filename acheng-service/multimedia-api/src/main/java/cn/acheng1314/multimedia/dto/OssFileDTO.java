package cn.acheng1314.multimedia.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

@Data
public class OssFileDTO {

    //文件类型 1=图片 2=视频 3=音频 4=apk 5异步转写音频文件，6常用语文件
    @NotNull(message = "文件类型不能为空")
    private Integer fileType;

    /**
     * 设备号，可空
     */
    private String deviceTag;

    private String fileSuffix;
}
