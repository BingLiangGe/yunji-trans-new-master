package cn.acheng1314.im.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.activerecord.Model;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * 群聊信息表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_group_info")
public class GroupInfo extends Model<GroupInfo> implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 群聊生成的唯一编码（群聊邀请码）
     */
    @TableField(value = "group_code")
    private String groupCode;

    /**
     * 群聊名称
     */
    @TableField(value = "group_name")
    private String groupName;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private LocalDateTime updateTime;

    /**
     * 群头像
     */
    @TableField(value = "head_pic_url")
    private String headPicUrl;

    /**
     * 群签名简介
     */
    @TableField(value = "signature")
    private String signature;

}
