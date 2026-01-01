package cn.acheng1314.trans.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 只存储音频文件
 *
 * @Title: 云盘文件DTO
 * @Author: X-TAN
 * @Date: 2020/6/6 17:03
 */
@Data
public class TransCloudFilePageDTO implements Serializable {

    //用户id
    private String userId;

    //当前页
    @NotNull(message = "列表查询必须有页码")
    private Integer pageNum;

    //分页大小
    @NotNull(message = "列表查询必须有每页条数")
    private Integer pageSize;

    //设备号
    private String deviceTag;

    //文件名
    private String fileName;

    //文件大小 kb
    private String fileSize;

    // 文件类型-VOICE：音频，JSON-json文本，TXT-文本，XML-xml文本
    private String fileType;

    //设备类型名
    private String deviceType;

    //网盘类型 LOCAL：归属地网盘 INTER：国际网盘
    private String skyDriveType;

    //业务类型 ASYNC_TRANSFER
    private String businessType;


}
