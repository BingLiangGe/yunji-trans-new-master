package cn.acheng1314.trans.enums;

import lombok.Getter;

/**
 * 区域代码
 */
@Getter
public enum RegionCodeEnum {
    cn(1L, "cn", "中国"),
    hk(2L, "hk", "香港"),
    jp(3L, "jp", "日本"),
    singapore(4L, "singapore", "新加坡");
    private Long id;
    private String code;
    private String description;

    RegionCodeEnum(Long id, String code, String description) {
        this.id = id;
        this.code = code;
        this.description = description;
    }

    public static RegionCodeEnum getRegionCodeEnum(String code) {
        for (RegionCodeEnum areaCodeApi : RegionCodeEnum.values()) {

            if (areaCodeApi.code.equals(code)) {
                return areaCodeApi;
            }
        }
        return null;
    }

    public static RegionCodeEnum getRegionCodeEnum(Long id) {
        for (RegionCodeEnum areaCodeApi : RegionCodeEnum.values()) {
            if (areaCodeApi.id.equals(id)) {
                return areaCodeApi;
            }
        }
        return null;
    }
}
