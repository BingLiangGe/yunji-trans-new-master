package test.im;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.im.dto.ImMessageInfoDTO;
import cn.acheng1314.im.enums.EventTypeEnum;
import cn.acheng1314.trans.enums.ActionEnum;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import okhttp3.Response;
import okhttp3.WebSocket;
import okhttp3.WebSocketListener;

import java.util.Scanner;

public class ImMessageTest2 {

    private static final String sender = "13";

    private static final String receiver = "1";

    @SneakyThrows
    public static void main(String[] args) {
        System.out.println("----------------IM----------------");
        WebSocketListener webSocketListener = new WebSocketListener() {
            @Override
            public void onOpen(WebSocket webSocket, Response response) {
                System.out.println("-----open-----");
            }

            @Override
            public void onMessage(WebSocket webSocket, String text) {
                System.out.println(text);
            }
        };
        WebSocket webSocket = OkUtil.instance("ws://localhost:7999?deviceTag=60&clientType=MAC").method(HttpMethod.WS).initWs(webSocketListener);
        while (true) {
            System.out.println("请输入发送的消息");
            Scanner messageScanner = new Scanner(System.in);
            String message = messageScanner.next();
            if ("EXIT".equalsIgnoreCase(message)) {
                System.err.println(sender + "退出聊天");
                System.exit(0);
            }
            ImMessageInfoDTO imMessageInfoDTO = new ImMessageInfoDTO();
            imMessageInfoDTO.setEvent(EventTypeEnum.SEND_FRIEND_MESSAGE.name());
            imMessageInfoDTO.setMessage(message);
            imMessageInfoDTO.setSender(sender);
            imMessageInfoDTO.setReceiver(receiver);
            JSONObject request = JSON.parseObject(JSON.toJSONString(imMessageInfoDTO));
            request.put("action", ActionEnum.im.getAction());
            webSocket.send(request.toString());
        }
    }
}
