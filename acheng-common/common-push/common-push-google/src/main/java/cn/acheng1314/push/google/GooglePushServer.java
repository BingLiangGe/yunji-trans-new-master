package cn.acheng1314.push.google;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.google.api.client.googleapis.auth.oauth2.GoogleCredential;
import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import com.google.common.collect.ImmutableList;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.messaging.*;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.CollectionUtils;

import java.io.FileInputStream;
import java.io.IOException;
import java.util.*;

/**
 * 谷歌推送服务
 */
@Slf4j
public class GooglePushServer {

    //文档地址 https://firebase.google.com/docs/cloud-messaging/server?authuser=0
    //1.获取认证信息
    //1.1 根据环境变量获取token信息
    // 如果您的应用在非 Google 服务器环境中运行，则需要从 Firebase 项目下载服务帐号 JSON 文件。
    // 只要您有权访问包含私钥文件的文件系统，就可以通过环境变量 GOOGLE_APPLICATION_CREDENTIALS 利用这些手动获取的凭据向请求提供授权。
    // 如果您没有此类文件访问权限，则必须在代码中引用服务帐号文件，但这样做存在凭据泄露的风险，因此请务必谨慎。
    //1.2 根据json文件授权获取token
    //
    //2.推送消息
    //2.1 可根据FireBase SDK提供的send方法 Message（单个发送）MulticastMessage（批量发送）
    //2.2 使用HTTP请求发送
    //    请求参数描述 https://firebase.google.com/docs/reference/fcm/rest/v1/projects.messages?authuser=0


//    private static String getAccessToken() throws IOException {
//        //根据json文件生成token
//        GoogleCredential googleCredential = GoogleCredential
//                .fromStream(new FileInputStream("/Users/apple/config/google_auth_config.json"))
//                .createScoped(null);
//        googleCredential.refreshToken();
//        return googleCredential.getAccessToken();
//    }

    /**
     * 初始化谷歌推送认证
     * 项目启动时自动加载 后续无需维护
     */
    public static void initFirebaseAuth() {
        try {
            FirebaseOptions options = FirebaseOptions.builder()
                    .setCredentials(GoogleCredentials.getApplicationDefault())
                    .setDatabaseUrl("https://atomic-acrobat-302103-default-rtdb.firebaseio.com/")
                    .build();
            FirebaseApp.initializeApp(options);
        } catch (Exception e) {
            log.error("加载谷歌推送服务失败", e);
        }
    }

    /**
     * 自定义消息内容
     * token和topic只能有一个
     *
     * @param token         指定设备
     * @param notification  推送提示配置
     * @param androidConfig 安卓配置项
     * @param apnsConfig    ios配置项
     * @param data          自定义字段
     * @param topic         主题
     */
    public static void sendMessage(String token, Notification notification, AndroidConfig androidConfig, ApnsConfig apnsConfig, Map<String, String> data, String topic) {
        try {
            Message message = Message.builder()
                    .setTopic(topic)//主题 设备订阅了这个topic才会发送
                    .setNotification(notification)//通知： 配置标题、内容
                    .putAllData(data)
                    .setToken(token)//指定设备
                    .setAndroidConfig(androidConfig)//安卓配置
                    .setApnsConfig(apnsConfig)//IOS配置
                    .build();
            //    {
            //      "name":"projects/myproject-b5ae1/messages/0:1500415314455276%31bd1c9631bd1c96"
            //    }
            String send = FirebaseMessaging.getInstance().send(message);
        } catch (FirebaseMessagingException e) {
            log.error("", e);
            log.info("消息推送失败,推送设备:{}, 主题{}", token, topic);
        }
    }

    /**
     * 根据设备进行消息推送
     *
     * @param token   设备
     * @param message 推送信息
     * @param title   标题
     * @param imgUrl  图片
     * @param data    自定义消息
     */
    public static void sendMessage(String token, String message, String title, String imgUrl, Map<String, String> data) {
        sendMessage(token
                , Notification.builder()
                        .setImage(imgUrl)
                        .setBody(message)
                        .setTitle(title)
                        .build(),
                null,
                null,
                data,
                null);
    }

    /**
     * 根据主题进行消息推送
     *
     * @param topic   主题
     * @param message 推送信息
     * @param title   标题
     * @param imgUrl  图片
     * @param data    自定义消息
     */
    public static void sendMessageByTopic(String topic, String message, String title, String imgUrl, Map<String, String> data) {
        sendMessage(null
                , Notification.builder()
                        .setImage(imgUrl)
                        .setBody(message)
                        .setTitle(title)
                        .build(),
                null,
                null,
                data,
                topic);
    }

    public static List<String> batchSendMessage(List<String> tokens, String message, String title, String imgUrl, Map<String, String> data) {
        return batchSendMessage(
                tokens,
                Notification.builder()
                        .setTitle(title)
                        .setBody(message)
                        .setImage(imgUrl)
                        .build(),
                null,
                null,
                data,
                null
        );
    }

    public static List<String> batchSendMessage(List<String> tokens, Notification notification, AndroidConfig androidConfig, ApnsConfig apnsConfig, Map<String, String> data, String topic) {
        if (CollectionUtils.isEmpty(tokens)) {
            throw new BusinessException("推送设备不能为空");
        }
        if (tokens.size() > 499) {
            throw new BusinessException("批量推送数量不能大于500");
        }
        List<String> failedTokens = new ArrayList<>();
        try {
            MulticastMessage message = MulticastMessage.builder()
//                    .(topic)//主题 设备订阅了这个topic才会发送
                    .setNotification(notification)//通知： 配置标题、内容
                    .putAllData(data)
                    .addAllTokens(tokens)//指定设备
                    .setAndroidConfig(androidConfig)//安卓配置
                    .setApnsConfig(apnsConfig)//IOS配置
                    .build();
            BatchResponse response = FirebaseMessaging.getInstance().sendMulticast(message);
            if (response.getFailureCount() > 0) {
                List<SendResponse> responses = response.getResponses();
                for (int i = 0; i < responses.size(); i++) {
                    if (!responses.get(i).isSuccessful()) {
                        // The order of responses corresponds to the order of the registration tokens.
                        failedTokens.add(tokens.get(i));
                    }
                }
            }
        } catch (FirebaseMessagingException e) {
            log.error("", e);
            log.info("消息批量推送失败 主题{}", topic);
        }
        return failedTokens;
    }


    public static void main(String[] args) throws IOException, FirebaseMessagingException {
        Map<String, String> getenv = System.getenv();

        initFirebaseAuth();

//        firebaseApp
//        //1、使用HTTP发送消息
//        OkUtil.instance("https://fcm.googleapis.com/v1/projects/myproject-b5ae1/messages:send")
//                .header("Authorization", "Bearer " + accessToken)
//                .method(HttpMethod.POST)
//                .params("", "")
//                .execute();
//        //根据json文件生成token
//        GoogleCredential googleCredential = GoogleCredential
//                .fromStream(new FileInputStream("/Users/apple/config/google_auth_config.json"))
//                .createScoped(FIREBASE_SCOPES);
//        googleCredential.getAccessToken();
//        googleCredential.refreshToken();
//        return googleCredential.getAccessToken();
//        FirebaseApp.initializeApp(options);


        //2、使用FireBase SDK发送消息
        //token为客户端的googleToken，从SDK中获取
        //https://firebase.google.com/docs/cloud-messaging/send-message?authuser=0
        Message message = Message.builder()
//                .setTopic("test")//主题
                .setNotification(
                        Notification.builder()
                                .setTitle("$GOOG up 1.43% on the day")
                                .setBody("$GOOG gained 11.80 points to close at 835.67, up 1.43% on the day.")
                                .setImage("")//图片地址
                                .build()//消息栏推送
                )//通知： 配置标题、内容
                .putData("score", "850")//自定义消息
                .putData("time", "2:45")
                .setToken("123456")//指定设备
//                .setAndroidConfig(AndroidConfig.builder()
//                        .setTtl(100)//超时时间
//                        .setNotification(AndroidNotification.builder()
//                                .setColor("")
//                                .setImage("")
//                                .build())
//                        .build())//安卓设备配置
//                .setApnsConfig(ApnsConfig.builder()
//                        .setAps(Aps.builder()
//                                .setBadge(50)
//                                .build())
//                        .build())//IOS配置
                .build();
        String send = FirebaseMessaging.getInstance().send(message);
        System.out.println(send);
//
//        //多tokens
//        List<String> tokens = new ArrayList<>();
//
//        //批量发送 最多指定500个
//        MulticastMessage multicastMessage = MulticastMessage.builder()
//                .putData("score", "850")
//                .putData("time", "2:45")
//                .addAllTokens(tokens)
//                .build();
//        BatchResponse response = FirebaseMessaging.getInstance().sendMulticast(multicastMessage);
//        if (response.getFailureCount() > 0) {
//            List<SendResponse> responses = response.getResponses();
//            List<String> failedTokens = new ArrayList<>();
//            for (int i = 0; i < responses.size(); i++) {
//                if (!responses.get(i).isSuccessful()) {
//                    // The order of responses corresponds to the order of the registration tokens.
//                    failedTokens.add(tokens.get(i));
//                }
//            }
//            System.out.println("List of tokens that caused failures: " + failedTokens);
//        }
//        System.out.println("");
    }
}
