package cn.acheng1314.trans.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.InputStream;
import java.math.BigDecimal;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class TransCloudFileUploadDTO {

    private String deviceTag;

    private String fileName;

    private BigDecimal fileSize;

    private Integer langId;

    private BigDecimal time;

    private String ossUrl;

    private String ossFolder;

    private String ossKey;

    private String skyDriveType;

    private String fileType;

    private String deviceType;

    private String businessType;

    private String ext;

    private InputStream data;
}
