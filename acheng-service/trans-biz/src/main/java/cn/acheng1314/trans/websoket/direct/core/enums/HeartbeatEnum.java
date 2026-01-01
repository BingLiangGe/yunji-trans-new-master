package cn.acheng1314.trans.websoket.direct.core.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum HeartbeatEnum {
    OPEN(1),
    CLOSE(-1);

    private final Integer code;
}