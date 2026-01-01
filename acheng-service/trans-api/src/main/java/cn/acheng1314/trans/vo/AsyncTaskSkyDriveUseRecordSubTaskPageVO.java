package cn.acheng1314.trans.vo;

import acheng1314.cn.util.okhttp.utils.FileUtil;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/7/3 15:10
 */
@Data
public class AsyncTaskSkyDriveUseRecordSubTaskPageVO implements Serializable {
    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 网盘大小（KB）
     */
    private String fileSize;

    /**
     * 文件地址
     */
    private String fileUrl;

    /**
     * 状态值
     */
    private String status;

    /**
     * 语言id
     */
    private Integer languageId;

    /**
     * 状态描述
     */
    private String statusDesc;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 转换网盘使用记录给前端的参数
     *
     * @param fileName   文件名
     * @param fileSize   文件大小
     * @param status     状态
     * @param languageId 语言id
     * @param statusDesc 状态描述
     * @param createTime 创建时间
     * @return
     */
    public static AsyncTaskSkyDriveUseRecordSubTaskPageVO convertAsyncTaskSkyDriveUseRecordPageVO(String fileName, BigDecimal fileSize, String status, Integer languageId, String statusDesc, LocalDateTime createTime, String fileUrl) {
        AsyncTaskSkyDriveUseRecordSubTaskPageVO taskVO = new AsyncTaskSkyDriveUseRecordSubTaskPageVO();
        taskVO.setCreateTime(createTime);
        taskVO.setFileName(fileName);
        taskVO.setStatusDesc(statusDesc);
        taskVO.setLanguageId(languageId);
        taskVO.setStatus(status);
        taskVO.setFileUrl(fileUrl);
        taskVO.setFileSize(FileUtil.addCompanyToString(fileSize));
        return taskVO;
    }

}
