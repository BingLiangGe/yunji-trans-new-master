package cn.acheng1314.trans.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_trans_cloud_file")
public class TransCloudFile extends Model<TransCloudFile> {

    /**
     * 文件id
     */
    @TableId(value = "file_id", type = IdType.INPUT)
    private String fileId;
    /**
     * 设备编号
     */
    @TableField("device_tag")
    private String deviceTag;

    @TableField("region_id")
    private Integer regionId;

    /**
     * 文件名，可修改
     */
    @TableField("file_name")
    private String fileName;

    /**
     * 文件大小
     */
    @TableField("file_size")
    private BigDecimal fileSize;

    /**
     * 语言id
     */
    @TableField("lang_id")
    private Integer langId;

    /**
     * 时长（s）
     */
    @TableField("time")
    private BigDecimal time;

    /**
     * oss地址
     */
    @TableField("oss_url")
    private String ossUrl;

    /**
     * oss文件夹
     */
    @TableField("oss_folder")
    private String ossFolder;

    /**
     * oss的key
     */
    @TableField("oss_key")
    private String ossKey;

    /**
     * 网盘类型  LOCAL：归属地网盘 INTER：国际网盘
     */
    @TableField("sky_drive_type")
    private String skyDriveType;

    /**
     * 文件类型
     *
     * @see cn.acheng1314.trans.enums.CloudFileTypeEnum
     */
    @TableField("file_type")
    private String fileType;

    /**
     * 设备类型
     */
    @TableField("device_type")
    private String deviceType;

    /**
     * 业务类型 ASYNC_TRANSFER
     */
    @TableField("business_type")
    private String businessType;

    /**
     * 额外描述
     */
    @TableField("ext")
    private String ext;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
