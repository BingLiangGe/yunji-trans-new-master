package cn.acheng1314.system.enums;

import lombok.Getter;

/**
 * 菜单类型枚举
 */
public enum MenuType {

    /**
     * 菜单
     */
    MENU(0, "菜单"),
    /**
     * 按钮
     */
    BUTTON(1, "按钮");


    @Getter
    private final Integer code;
    private final String name;

    MenuType(Integer code, String name) {
        this.code = code;
        this.name = name;
    }

    public MenuType getByCode(Integer code) {
        MenuType[] values = MenuType.values();
        for (MenuType value : values) {
            if (value.code.equals(code)) {
                return value;
            }
        }
        return null;
    }


}
