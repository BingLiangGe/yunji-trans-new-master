package cn.acheng1314.device.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 网盘类型
 */
@Getter
@AllArgsConstructor
public enum SkydriveTypeEnum {

    LOCAL("LOCAL", "归属地网盘"),
    INTERNATION("INTER", "国际网盘");
    /**
     * code码
     */
    private final String code;
    /**
     * 描述
     */
    private final String desc;

    public static SkydriveTypeEnum checkCode(String code) {
        return Arrays.stream(SkydriveTypeEnum.values())
                .filter(typeEnum -> typeEnum.getCode().equals(code))
                .findFirst().orElse(null);
    }
}
