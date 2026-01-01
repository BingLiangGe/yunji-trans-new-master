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
 * 好友漫游聊天记录表
 */
@EqualsAndHashCode(callSuper = true)
@Data
@TableName("t_im_friend_chat_record")
public class FriendChatRecord extends Model<FriendChatRecord> implements Serializable {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /**
     * 用户关系绑定id
     */
    @TableField(value = "user_pairing_code")
    private String userPairingCode;

    /**
     * 聊天记录文件访问地址
     */
    @TableField(value = "oss_url")
    private String ossUrl;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private LocalDateTime createTime;

    /**
     * 文件的最后写入时间
     */
    @TableField(value = "last_write_time")
    private LocalDateTime lastWriteTime;

}
