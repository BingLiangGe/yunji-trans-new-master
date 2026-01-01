package cn.acheng1314.youdao.model;

import acheng1314.cn.enums.StnStatusEnum;
import cn.acheng1314.youdao.enums.YoudaoStnStatusEnum;
import cn.acheng1314.youdao.service.IWebSocketService;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.Serializable;

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class YouDaoWsListenerWrapper extends WebSocketListener implements Serializable {

    /**
     * 有道实时翻译ws请求的唯一标志
     */
    private String tag;

    private IWebSocketService webSocketService;

    public YouDaoWsListenerWrapper(String tag, IWebSocketService webSocketService) {
        this.tag = tag;
        this.webSocketService = webSocketService;
    }

    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        log.info("翻译服务 -> 实时转写，打开链接：{}", response.toString());
        super.onOpen(webSocket, response);
    }

    @Override
    public void onMessage(WebSocket webSocket, String text) {
        YouDaoStnWrapperResult youDaoStnWrapperResult = JSONObject.parseObject(text, YouDaoStnWrapperResult.class);

        //成功，再检查是否为
        if (YoudaoStnStatusEnum.ok.getCode().equals(youDaoStnWrapperResult.getErrorCode())) {
            YouDaoStnResult result = youDaoStnWrapperResult.getResult();
            if ("recognition".equals(youDaoStnWrapperResult.getAction())) {
                if (null != result) {
                    if (null != webSocketService) {
                        webSocketService.notifyTrans(tag, !result.getPartial(), result.getSegId(), result.getContext(), result.getTranContent(), StnStatusEnum.DOING);
                    }
                }
            }
        } else if (YoudaoStnStatusEnum.timeout.getCode().equals(youDaoStnWrapperResult.getErrorCode())) {
            //超时关闭连接
            if (null != webSocketService) {
                webSocketService.notifyTrans(tag, false, -1, null, null, StnStatusEnum.END);
                webSocketService.remove(tag);
            }
        } else {
            //出错了
            webSocketService.notifyTrans(tag, false, -1, null, null, StnStatusEnum.ERROR);
        }

        log.info("翻译服务 -> 实时转写，返回内容：{}", text);

        super.onMessage(webSocket, text);
    }

    @Override
    public void onMessage(WebSocket webSocket, ByteString bytes) {
        log.info("翻译服务 -> 实时转写，返回内容长度：{}", bytes.size());
        super.onMessage(webSocket, bytes);
    }

    @Override
    public void onClosing(WebSocket webSocket, int code, String reason) {
        log.info("翻译服务 -> 实时转写，关闭连接中：{}，原因：{}", code, reason);
        if (null != webSocketService) {
            webSocketService.remove(tag);
        }
        super.onClosing(webSocket, code, reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        log.info("翻译服务 -> 实时转写，关闭连接：{}，原因：{}", code, reason);
        super.onClosed(webSocket, code, reason);
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, Response response) {
        log.info("翻译服务 -> 实时转写，异常：{}，原因：{}", t.getMessage(), response.toString());
        super.onFailure(webSocket, t, response);
    }


}
