package cn.acheng1314.iflytek.socket;

import acheng1314.cn.enums.StnStatusEnum;
import cn.acheng1314.iflytek.enums.IflytekStnStatusEnum;
import cn.acheng1314.iflytek.model.IflytekStnResult;
import cn.acheng1314.iflytek.model.IflytekStnWrapperResult;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;
import okio.ByteString;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
@Slf4j
public class IflytekWsListenerWrapper extends WebSocketListener implements Serializable {

    private Map<String, List<String>> resultMap = new ConcurrentHashMap<>();

    private static final String pattern = "[`~!@#$^&*)=|}':;,\\].>》/?！￥…）—】‘；：“。，、？ ]";

    /**
     * 有道实时翻译ws请求的唯一标志
     */
    private String tag;

    private IflytekWebSocketService webSocketService;

    public IflytekWsListenerWrapper(String tag, IflytekWebSocketService webSocketService) {
        this.tag = tag;
        this.webSocketService = webSocketService;
        resultMap.putIfAbsent(tag, new ArrayList<>());
    }

    @Override
    public void onOpen(WebSocket webSocket, Response response) {
        log.info("翻译服务 -> 实时转写，打开链接：{}", response.toString());
        super.onOpen(webSocket, response);
    }

    @Override
    public void onMessage(WebSocket webSocket, String text) {
        IflytekStnWrapperResult wrapperResult = JSONObject.parseObject(text, IflytekStnWrapperResult.class);
        switch (wrapperResult.getAction()) {
            case "started": {
                log.info("科大讯飞实时转写 -> 握手成功 :{}", text);
                if (IflytekStnStatusEnum.OK.getCode().equals(wrapperResult.getCode())) {
                    webSocketService.getCountDownLatch(tag).countDown();
                }
                break;
            }
            case "error": {
                log.info("科大讯飞实时转写 -> 连接错误:{}", text);
                webSocketService.remove(tag);
                webSocketService.notifyTrans(tag, -1, null, Boolean.FALSE, StnStatusEnum.ERROR);
                break;
            }
            case "result": {
                if (null == webSocketService) return;
                if (wrapperResult.getCode().equals(IflytekStnStatusEnum.OK.getCode())) {
                    IflytekStnResult stnResult = convertData(wrapperResult.getData());
                    int segId = resultMap.get(tag).size() + 1;

                    if (Boolean.TRUE.equals(stnResult.getType())) {
                        String substring = stnResult.getText().substring(0, 1);
                        if (Pattern.matches(pattern, substring)) {
                            stnResult.setText(stnResult.getText().substring(1).concat(substring));
                        }
                        resultMap.get(tag).add(stnResult.getText());
                    }
                    notifyTrans(segId, stnResult.getType(), stnResult.getText());
                } else {
                    webSocketService.remove(tag);
                    webSocketService.notifyTrans(tag, -1, null, Boolean.FALSE, StnStatusEnum.ERROR);
                }
                break;
            }
            default: {
                webSocketService.remove(tag);
                webSocketService.notifyTrans(tag, -1, null, Boolean.FALSE, StnStatusEnum.ERROR);
                throw new IllegalStateException("科大讯飞消息action出错，无法感知action类型 action: " + wrapperResult.getAction());
            }
        }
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
        if (null != webSocketService) webSocketService.remove(tag);
        super.onClosing(webSocket, code, reason);
    }

    @Override
    public void onClosed(WebSocket webSocket, int code, String reason) {
        log.info("翻译服务 -> 实时转写，关闭连接：{}，原因：{}", code, reason);
        if (null != webSocketService) webSocketService.remove(tag);
        super.onClosed(webSocket, code, reason);
    }

    @Override
    public void onFailure(WebSocket webSocket, Throwable t, Response response) {
        log.info("科大讯飞 ws -> onFailure返回信息 -> {}", JSON.toJSONString(response));
        super.onFailure(webSocket, t, response);
    }

    /**
     * 推送给观察者
     *
     * @param segId     句子顺序
     * @param partial   本句是否已经修正好
     * @param resultStr 句子结果
     */
    private void notifyTrans(Integer segId, Boolean partial, String resultStr) {
        if (Boolean.TRUE.equals(webSocketService.getEndFlag(tag))) {
            webSocketService.notifyTrans(tag, segId, resultStr, partial, StnStatusEnum.DOING);
            if(Boolean.TRUE.equals(partial)){
                webSocketService.notifyTrans(tag, -1, null, Boolean.FALSE, StnStatusEnum.END);
                webSocketService.remove(tag);
                resultMap.remove(tag);
            }
        } else {
            webSocketService.notifyTrans(tag, segId, resultStr, partial, StnStatusEnum.DOING);
        }

    }

    private IflytekStnResult convertData(String data) {
        IflytekStnResult result = new IflytekStnResult();
        JSONObject jsonObject = JSON.parseObject(data);
        result.setSegId(jsonObject.getInteger("seg_id"));
        JSONObject st = jsonObject.getJSONObject("cn").getJSONObject("st");
        Integer type = st.getInteger("type");
        if (0 == type) result.setType(Boolean.TRUE);
        if (1 == type) result.setType(Boolean.FALSE);
        JSONArray ws = ((JSONObject) st.getJSONArray("rt").get(0)).getJSONArray("ws");
        String txt = ws.stream()
                .map(item -> (JSONObject) item)
                .map(item -> item.getJSONArray("cw").get(0))
                .map(item -> (JSONObject) item)
                .map(item -> item.getString("w"))
                .collect(Collectors.joining());
        result.setText(txt);
        return result;
    }
}
