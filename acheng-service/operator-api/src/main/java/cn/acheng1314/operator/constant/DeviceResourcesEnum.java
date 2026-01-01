package cn.acheng1314.operator.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.Arrays;

/**
 * 资源类型枚举
 */
@Getter
@AllArgsConstructor
public enum DeviceResourcesEnum {
    VOICE("VOICE", "语音包"),
    LOCAL("LOCAL", "归属地网盘"),
    INTER("INTER", "国际网盘"),
    VIP("VIP", "会员套餐"),
    YUN_COIN("YUN_COIN","云币充值");

    /**
     * code码
     */
    private String code;
    /**
     * 描述
     */
    private String desc;

    public static DeviceResourcesEnum checkCode(String code) {
        return Arrays.stream(DeviceResourcesEnum.values())
                .filter(deviceResourcesEnum -> deviceResourcesEnum.getCode().equals(code))
                .findFirst().orElse(null);
    }

}
