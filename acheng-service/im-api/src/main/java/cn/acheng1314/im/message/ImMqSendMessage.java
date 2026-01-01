package cn.acheng1314.im.message;

import com.alibaba.fastjson.JSON;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
public class ImMqSendMessage implements Serializable {

    /**
     * 用户id
     */
    private final List<String> userIds = new ArrayList<>();

    /**
     * 如果clientType存在值
     * 该字段为false时表示为指定推送客户端
     * 为true表示推送的客户端中排除该类型的客户端
     */
    private boolean clientTypeExclude;

    /**
     * 客户端类型
     * clientType为空表示推送所有客户端
     */
    private String clientType;

    /**
     * 发送给客户端的消息实体
     */
    private Serializable message;

    public static ImMqSendMessage builder() {
        return new ImMqSendMessage();
    }

    public ImMqSendMessage userId(String userId) {
        this.userIds.add(userId);
        return this;
    }

    public ImMqSendMessage userIds(List<String> userIds) {
        this.userIds.addAll(userIds);
        return this;
    }

    public ImMqSendMessage clientType(String clientType) {
        this.clientType = clientType;
        return this;
    }

    public ImMqSendMessage message(Serializable message) {
        this.message = message;
        return this;
    }

    public ImMqSendMessage clientTypeExclude(boolean clientTypeExclude) {
        this.clientTypeExclude = clientTypeExclude;
        return this;
    }

    public String toJSONString() {
        return JSON.toJSONString(this);
    }

}
