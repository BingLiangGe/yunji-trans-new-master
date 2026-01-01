package cn.acheng1314.trans.dto.ws.v5;

import cn.acheng1314.trans.enums.ResponseStatusEnum;
import lombok.Data;

@Data
public class BaseControlDTO {

    /**
     * 路由指令
     */
    private String action;

    /**
     * 消息code
     */
    private Integer code;

    /**
     * 消息
     */
    private String msg;

    /**
     * 唯一标识
     */
    private String seq;

    /**
     * 数据传输
     */
    private String data;

    /**
     * 翻译结果通知者
     */
    private String receiver;

    /**
     * 通知类型 p2p-针对receiver的消息通知 p2g-消息广播
     */
    private String notifyType;

    /**
     * 客户端类型
     */
    private String clientType;

    public void fail(ResponseStatusEnum statusEnum){
        this.setCode(statusEnum.getCode());
        this.setMsg(statusEnum.getMessage());
        this.setData(null);
    }

}
