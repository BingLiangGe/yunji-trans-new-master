package cn.acheng1314.im.vo;

import lombok.Builder;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
public class GroupInfoVO implements Serializable {
    private String groupId;          //id
    private String groupCode;       //群code
    private String groupName;        //真实姓名
    private LocalDateTime createTime;      //头像地址
    private String headPicUrl;        //网名
    private String signature;           //签名
    private Boolean isGroup = false;       //是否在群内
}
