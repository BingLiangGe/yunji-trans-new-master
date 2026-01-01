package cn.acheng1314.im.enums;

import acheng1314.cn.exceptions.ValidFailedException;

import java.util.HashMap;
import java.util.Map;

import static cn.acheng1314.im.enums.ImClientTypeEnum.ImClientParentTypeEnum.*;


public enum ImClientTypeEnum {

    /**
     * PC
     */
    WINDOWS,
    MAC,

    /**
     * MOBILE
     */
    ANDROID,
    IOS,

    /**
     * DEVICE
     */
    FO6,

    /**
     * 未传入登录客户端
     */
    XX;


    public enum ImClientParentTypeEnum {
        PC,

        MOBILE,

        DEVICE,

        /**
         * 未传入登录客户端
         */
        XX
    }

    private static final Map<ImClientTypeEnum, ImClientParentTypeEnum> map = new HashMap<>();

    static {
        map.put(WINDOWS, PC);
        map.put(MAC, PC);
        map.put(ANDROID, MOBILE);
        map.put(IOS, MOBILE);
        map.put(FO6, DEVICE);
        map.put(XX, ImClientParentTypeEnum.XX);
    }

    /**
     * 检查输入的客户端值是否正确
     *
     * @param clientType 客户端类型
     * @return
     */
    public static ImClientTypeEnum getClientEnum(String clientType) {
        for (ImClientTypeEnum value : ImClientTypeEnum.values()) {
            if (value.name().equalsIgnoreCase(clientType)) return value;
        }
        throw new ValidFailedException("链接传入的客户端参数有误，错误的客户端标记：" + clientType);
    }

    /**
     * 获取客户端机型归属
     *
     * @param clientType 客户端类型
     * @return
     */
    public static ImClientParentTypeEnum getClientTypeParentEnum(String clientType) {
        return map.get(getClientEnum(clientType));
    }
}
