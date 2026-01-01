package cn.acheng1314.iflytek.enums;

import lombok.Getter;

/**
 * 有道stn翻译的状态枚举
 */
public enum IflytekStnStatusEnum {

    /**
     * 0	success	成功
     * 10105	illegal access	没有权限	检查apiKey，ip，ts等授权参数是否正确
     * 10106	invalid parameter	无效参数	上传必要的参数， 检查参数格式以及编码
     * 10107	illegal parameter	非法参数值	检查参数值是否超过范围或不符合要求
     * 10110	no license	无授权许可	检查参数值是否超过范围或不符合要求
     * 10700	engine error	引擎错误	提供接口返回值，向服务提供商反馈
     * 10202	websocket connect error	websocket连接错误	检查网络是否正常
     * 10204	websocket write error	服务端websocket写错误	检查网络是否正常，向服务提供商反馈
     * 10205	websocket read error	服务端websocket读错误	检查网络是否正常，向服务提供商反馈
     * 16003	basic component error	基础组件异常	重试或向服务提供商反馈
     * 10800	over max connect limit	超过授权的连接数	确认连接数是否超过授权的连接数
     */

    /**
     * 超过授权的连接数
     */
    OVER_MAX("10800"),
    /**
     * 处理成功
     */
    OK("0");

    @Getter
    private final String code;

    IflytekStnStatusEnum(String code) {
        this.code = code;
    }
}
