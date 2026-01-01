package com.yunji.dto;

import lombok.*;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Title: 消息推送实体
 * @Author: X-TAN
 * @Description:
 * @Date: 2020/4/7 15:50
 * @Modifier:
 */
@Getter
@Builder(toBuilder = true)

public class ImSendMessageDto {
    /**
     * 发送者accid，用户帐号，最大32字符，
     * 必须保证一个APP内唯一
     */
    @NotBlank(message = "fromAccId不能为空")
    private String fromAccId;

    /**
     * ope=POINT_TO_POINT是表示accid即用户id，ope=GROUP_PUSH表示tid即群id
     */
    @NotBlank(message = "toId不能为空")
    private String toId;

    /**
     * 最大长度5000字符，JSON格式。
     */
    @NotBlank(message = "body不能为空")
    private String body;

    /**
     * TEXT 表示文本消息,IMAGE 表示图片，VOICE 表示语音，VIDEO 表示视频，POSITION 表示地理位置信息，FILE 表示文件，TIPS 表示提示消息，CUSTOMIZE 自定义消息类型（特别注意，对于未对接易盾反垃圾功能的应用，该类型的消息不会提交反垃圾系统检测）
     */
    @NotNull(message = "type不能为空")
    private Type type;

    /**
     * POINT_TO_POINT：点对点个人消息，GROUP_PUSH：群消息（高级群）
     */
    @NotNull(message = "ope不能为空")
    private Ope ope;



    @Getter
    @AllArgsConstructor
    public enum Ope {
        /**
         * 点对点
         */
        POINT_TO_POINT("0"),
        /**
         * 群推
         */
        GROUP_PUSH("1");
        private String value;
    }


    @Getter
    @AllArgsConstructor
    public enum Type {
        /**
         * 普通文本消息
         */
        TEXT("0"),
        /**
         * 图片
         */
        IMAGE("1"),
        /**
         * 音频
         */
        VOICE("2"),
        /**
         * 视频
         */
        VIDEO("3"),
        /**
         * 地理位置
         */
        POSITION("4"),
        /**
         * 文件
         */
        FILE("6"),
        /**
         * 提示
         */
        TIPS("10"),
        /**
         * 自定义
         */
        CUSTOMIZE("100");

        private String value;
    }
}



