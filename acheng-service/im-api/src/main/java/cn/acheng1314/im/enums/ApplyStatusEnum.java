package cn.acheng1314.im.enums;

import lombok.Getter;

@Getter
public enum ApplyStatusEnum {

    REFUSE(-1, "拒绝"),
    UNPROCESSED(0, "未处理"),
    AGREE(1, "同意");

    private final Integer status;
    private final String describe;

    ApplyStatusEnum(Integer status, String describe) {
        this.status = status;
        this.describe = describe;
    }
}
