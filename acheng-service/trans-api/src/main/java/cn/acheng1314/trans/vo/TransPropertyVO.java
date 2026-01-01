package cn.acheng1314.trans.vo;

import lombok.Data;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * @Title: 服务源表映射
 * @Author: X-TAN
 * @Date: 2020/4/10 22:19
 */
@Data
public class TransPropertyVO implements Serializable {

    private Integer id;

    /**
     * 翻译通道
     */
    private Integer channelId;

    /**
     * 翻译通道名称
     */
    private String channelName;

    /**
     * 服务名称
     */
    private String name;

    /**
     * 账号JSON数据
     */
    private String data;

    /**
     * 创建时间
     */
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    private LocalDateTime updateTime;

    /**
     * 状态 true启用 false禁用
     */
    private Boolean status;

    /**
     * 过期日期
     */
    private LocalDate expiredTime;
}
