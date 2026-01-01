package cn.acheng1314.user.enums;

import lombok.Getter;

public enum UserDiskOperationTypeEnum {

    //消费余额
    REDUCE_BALANCE(0),

    //回退余额
    BACK_BALANCE(1),

    //减少容量
    REDUCE_SIZE(2),

    //扩充容量
    EXPAND_SIZE(3);

    @Getter
    private final Integer code;

    UserDiskOperationTypeEnum(Integer code) {
        this.code = code;
    }

    public static UserDiskOperationTypeEnum getType(String type){
        UserDiskOperationTypeEnum[] values = UserDiskOperationTypeEnum.values();
        for (UserDiskOperationTypeEnum value : values) {
            if (value.name().equalsIgnoreCase(type)){
                return value;
            }
        }
        return null;
    }
}
