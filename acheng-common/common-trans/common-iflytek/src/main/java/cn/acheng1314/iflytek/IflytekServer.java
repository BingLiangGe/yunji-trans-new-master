package cn.acheng1314.iflytek;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.iflytek.enums.RaAsrQueryResultEnum;
import cn.acheng1314.iflytek.responce.ApiResponse;
import cn.acheng1314.iflytek.reuqest.PrepareRequest;
import cn.acheng1314.iflytek.util.EncryptUtil;
import cn.acheng1314.iflytek.util.UploadUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;

import java.io.FileInputStream;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * @Title: 科大讯飞服务类
 * @Author: X-TAN
 * @Date: 2020/6/4 19:54
 */
public class IflytekServer {

    /**
     * 预处理接口
     *
     * @param host      访问地址
     * @param appId     应用id
     * @param secretKey 应用秘钥
     * @param request   请求信息
     * @return 返回任务id
     */
    public static ApiResponse prepare(String host, String appId, String secretKey, PrepareRequest request) {
        Map<String, Object> prepareParam = getBaseAuthParam(appId, secretKey, null);
        prepareParam.put("file_len", request.getFileLength());
        prepareParam.put("file_name", request.getFileName());
        prepareParam.put("slice_num", request.getSliceNum());
        prepareParam.put("language", request.getLanguageCode());
        String response = OkUtil.instance(host.concat("prepare"))
                .params(prepareParam)
                .method(HttpMethod.POST)
                .execute();
        if (response == null) return null;
        return JSON.parseObject(response, ApiResponse.class);
    }

    /**
     * 上传分片内容
     *
     * @param host      请求地址
     * @param appId     应用id
     * @param secretKey 应用秘钥
     * @param taskId    任务id
     * @param sliceId   分片id
     * @param data      分片内容
     */
    public static ApiResponse upload(String host, String appId, String secretKey, String taskId, String sliceId, byte[] data) {
        Map<String, Object> uploadParam = getBaseAuthParam(appId, secretKey, taskId);
        uploadParam.put("slice_id", sliceId);
        String response = UploadUtil.upload(host.concat("upload"), uploadParam, data);
        if (StringUtils.isBlank(response)) return null;
        return JSON.parseObject(response, ApiResponse.class);
    }

    /**
     * 分片文件合并接口
     *
     * @param host      请求地址
     * @param appId     应用id
     * @param secretKey 应用秘钥
     * @param taskId    任务id
     */
    public static ApiResponse merge(String host, String appId, String secretKey, String taskId) {
        String response = OkUtil.instance(host.concat("merge"))
                .params(getBaseAuthParam(appId, secretKey, taskId))
                .method(HttpMethod.POST)
                .execute();
        if (StringUtils.isBlank(response)) return null;
        return JSON.parseObject(response, ApiResponse.class);
    }

    /**
     * 查询处理进度
     *
     * @param host      请求地址
     * @param appId     应用id
     * @param secretKey 应用秘钥
     * @param taskId    任务id
     * @return 查询处理进度状态枚举值
     */
    public static ApiResponse getProgress(String host, String appId, String secretKey, String taskId) {
        String response = OkUtil.instance(host.concat("getProgress"))
                .params(getBaseAuthParam(appId, secretKey, taskId))
                .method(HttpMethod.POST)
                .execute();
        if (StringUtils.isBlank(response)) return null;
        return JSON.parseObject(response, ApiResponse.class);
    }

    /**
     * @param host      请求地址
     * @param appId     应用id
     * @param secretKey 应用秘钥
     * @param taskId    任务id
     */
    public static ApiResponse getResult(String host, String appId, String secretKey, String taskId) {
        String response = OkUtil.instance(host.concat("getResult"))
                .params(getBaseAuthParam(appId, secretKey, taskId))
                .method(HttpMethod.POST)
                .execute();
        if (StringUtils.isBlank(response)) return null;
        return JSON.parseObject(response, ApiResponse.class);
    }

    /**
     * 获取每个接口都必须的鉴权参数
     *
     * @return
     */
    private static Map<String, Object> getBaseAuthParam(String appId, String secretKey, String taskId) {
        Map<String, Object> baseParam = new HashMap<>();
        String ts = String.valueOf(System.currentTimeMillis() / 1000L);
        baseParam.put("app_id", appId);
        baseParam.put("ts", ts);
        baseParam.put("signa", EncryptUtil.HmacSHA1Encrypt(Objects.requireNonNull(EncryptUtil.MD5(appId + ts)), secretKey));
        if (StringUtils.isNotBlank(taskId)) {
            baseParam.put("task_id", taskId);
        }
        return baseParam;
    }

    private static final String host = "https://raasr.xfyun.cn/api/";

    private static final String appId = "5ed852f9";

    private static final String secretKey = "14ddbb07429eb5c460e580ec7dc9c0c7";

    @SneakyThrows
    private static String getTaskId() {
        byte[] bytes = getBytes("/Users/x-tan/Desktop/你好.wav");
        PrepareRequest request = PrepareRequest.builder()
                .languageCode("cn")
                .sliceNum(1)
                .fileName("hello.wav")
                .fileLength(bytes.length)
                .build();
        ApiResponse prepare = prepare(host, appId, secretKey, request);
        if (prepare != null && StringUtils.isNotBlank(prepare.getData())) {
            return prepare.getData();
        }
        return null;
    }

    /**
     * @param args
     */
    @SneakyThrows
    public static void main(String[] args) {
//        String taskId = getTaskId();
//        System.out.println("taskId:" + taskId);
//        SliceIdGenerator sliceIdGenerator = new SliceIdGenerator();
//        System.out.println(upload(host, appId, secretKey, taskId, sliceIdGenerator.getNextSliceId(), getBytes("/Users/x-tan/Desktop/你好.wav")));
//        System.out.println(merge(host, appId, secretKey, taskId));

        while (true) {
            ApiResponse progress = getProgress(host, appId, secretKey, "d1db6a9d2ee843409ec91dbb9366e62f");
            JSONObject jsonObject = JSON.parseObject(progress.getData());
            if (RaAsrQueryResultEnum.TRANSCRIBE_RESULT_UPLOAD_FINISH.getStatus().equals(jsonObject.getInteger("status"))) {
                System.out.println(getResult(host, appId, secretKey, "d1db6a9d2ee843409ec91dbb9366e62f"));
                break;
            }
        }
    }

    @SneakyThrows
    private static byte[] getBytes(String url) {
        byte[] slice = new byte[10 * 1024 * 1024];
        try (FileInputStream fis = new FileInputStream(url)) {
            int len;
            while ((len = fis.read(slice)) > 0) {
                if (fis.available() == 0) {
                    slice = Arrays.copyOfRange(slice, 0, len);
                }
            }
        }
        return slice;
    }

}
