package cn.acheng1314.im.enums;

import acheng1314.cn.exceptions.ValidFailedException;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 用户与群聊的状态
 */
@AllArgsConstructor
@Getter
public enum UserGroupStatusEnum {

    /**
     * 屏蔽群消息
     */
    SHIELD(-1),

    /**
     * 接受消息但不提醒
     */
    WITHOUT_REMINDING(0),

    /**
     * 接受消息并且提醒
     */
    REMINDING(1);

    private final Integer status;

    public static UserGroupStatusEnum getEnum(Integer status) {
        if (null == status) throw new ValidFailedException("用户对应群聊的状态码不能为空");
        for (UserGroupStatusEnum value : UserGroupStatusEnum.values()) {
            if (value.getStatus().equals(status)) return value;
        }
        throw new ValidFailedException("用户与群聊的状态码错误，错误码为：" + status);
    }
}
