package cn.acheng1314.trans.vo;

import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 翻译记录表
 */

@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class TransAsyncDocTaskVO extends Model<TransAsyncDocTaskVO> {

    private String taskNo;

    private String fileId;

    /**
     * 翻译通道返回的任务id
     */
    private String deviceTag;

    /**
     * 渠道id
     */
    private Integer regionId;

    /**
     * 翻译通道id
     */
    private Integer channelId;

    /**
     * 转写状态：-1-转写失败，1-创建完成，2-上传中，3-转写中，4-转写完成
     */
    private Integer status;

    /**
     * 转写状态：任务状态值的描述信息
     */
    private String msg;

    /**
     * 语言id
     */
    private Integer langId;

    /**
     * 文件名称
     */
    private String fileName;

    /**
     * 文件大小
     */
    private BigDecimal fileSize;

    /**
     * 网盘类型
     */
    private String skyDriveType;

    /**
     * 是否已经删除了文件
     */
    private Boolean isDel;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 修改时间
     */
    private LocalDateTime updateTime;

    /**
     * 公网地址
     */
    private String url;

}

