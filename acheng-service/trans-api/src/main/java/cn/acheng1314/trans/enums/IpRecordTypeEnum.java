package cn.acheng1314.trans.enums;

import lombok.Getter;

public enum IpRecordTypeEnum {

    ACTIVITY(0),
    TRANS(1);

    @Getter
    private Integer type;

    IpRecordTypeEnum(Integer type) {
        this.type = type;
    }

    public static IpRecordTypeEnum getRecordType(Integer type) {
        for (IpRecordTypeEnum ipRecordTypeEnum : IpRecordTypeEnum.values()) {
            if (ipRecordTypeEnum.type.equals(type)) {
                return ipRecordTypeEnum;
            }
        }
        return null;
    }
}
