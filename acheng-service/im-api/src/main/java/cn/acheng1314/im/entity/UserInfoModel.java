package cn.acheng1314.im.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 用户在线状态与基本信息缓存对象
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoModel implements Serializable {
    private String userId;
    private Boolean isOnline;
}
