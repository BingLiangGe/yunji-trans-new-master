package cn.acheng1314.im.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.io.Serializable;

@Data
public class ImMessageInfoDTO implements Serializable {

    /**
     * 发送人用户id
     */
    @NotBlank(message = "发送人用户id不能为空")
    private String sender;

    /**
     * 接收的用户id，或者群聊id
     */
    @NotBlank(message = "接收的用户id，或者群聊id不能为空")
    private String receiver;

    /**
     * 消息事件
     *
     * @see cn.acheng1314.im.enums.EventTypeEnum
     */
    @NotBlank(message = "事件不能为空")
    private String event;

    /**
     * 消息体json
     */
    @NotBlank(message = "消息体不能为空")
    private String message;


}
