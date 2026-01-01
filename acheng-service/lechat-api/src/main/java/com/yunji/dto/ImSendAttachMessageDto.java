package com.yunji.dto;

import com.alibaba.fastjson.JSONObject;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * @Title: IM系统自定义消息推送实体
 * @Author: X-TAN
 * @Description:
 * @Date: 2020/4/7 17:09
 * @Modifier:
 */
@Getter
@Builder(toBuilder = true)
public class ImSendAttachMessageDto {

    /**
     * 发送者accId
     */
    @NotBlank(message = "fromAccId")
    private String fromAccId;

    /**
     * 接受者accId
     */
    @NotBlank(message = "toId不能为空")
    private String toId;

    /**
     * 0：点对点自定义通知，1：群消息自定义通知，其他返回414
     */
    @NotBlank(message = "msgType不能为空")
    private MsgType msgType;

    /**
     * 通知内容
     */
    @NotBlank(message = "body不能为空")
    private JSONObject body;

    /**
     * 推送主题
     */
    @NotNull(message = "topic不能为空")
    private Topic topic;


    @Getter
    @AllArgsConstructor
    public enum MsgType {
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


    public static JSONObject convertBody(Integer code, String msg, Object data) {
        JSONObject json = new JSONObject();
        json.put("code", code);
        json.put("msg", msg);
        json.put("data", data);
        return json;
    }

    public static JSONObject convertBody(Integer code, String msg) {
        return convertBody(code, msg, null);
    }

    public static JSONObject successBody() {
        return convertBody(200, "成功");
    }

    public static JSONObject successBody(Object data) {
        return convertBody(200, "成功", data);
    }

    @Getter
    @AllArgsConstructor
    public enum Topic {
        /**
         * 添加朋友
         */
        TYPE_ADD_FRIEND
    }
}
