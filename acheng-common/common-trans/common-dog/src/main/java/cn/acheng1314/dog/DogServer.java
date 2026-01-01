package cn.acheng1314.dog;

import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import acheng1314.cn.util.okhttp.utils.FileUtil;
import cn.acheng1314.dog.model.DogRequest;
import cn.acheng1314.dog.model.DogTransProgress;
import cn.acheng1314.dog.model.DogUploadResponse;
import cn.acheng1314.dog.utils.CreateSignUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.util.IOUtils;
import lombok.extern.slf4j.Slf4j;
import okhttp3.Response;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.commons.lang3.StringUtils;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/24 13:45
 */
@Slf4j
public class DogServer {

    /**
     * 文件上传
     *
     * @param request
     * @return
     */
    public static DogUploadResponse upload(DogRequest request){
        String execute = OkUtil.instance("https://www.fanyigou.com/TranslateApi/api/uploadTranslate")
                .params(getParams(request))
                .params(request.getFileName(), request.getFile())
                .method(HttpMethod.POST)
                .execute();
        if (StringUtils.isBlank(execute)) {
            return DogUploadResponse.fail();
        }
        JSONObject jsonObject = JSON.parseObject(execute);
        if (!"100".equals(jsonObject.getString("code").toUpperCase())) {
            return DogUploadResponse.fail(jsonObject.getString("msg"));
        }
        JSONObject data = jsonObject.getJSONObject("data");
        if (data == null) {
            return DogUploadResponse.fail();
        }
        return DogUploadResponse.builder()
                .tid(data.getString("tid"))
                .msg(jsonObject.getString("msg"))
                .status(Boolean.TRUE)
                .build();
    }

    public static DogTransProgress transProgress(DogRequest request) {
        String execute = OkUtil.instance("https://www.fanyigou.com/TranslateApi/api/queryTransProgress")
                .method(HttpMethod.POST)
                .params(getParams(request))
                .execute();
        if (StringUtils.isBlank(execute)) {
            return DogTransProgress.fail();
        }
        JSONObject jsonObject = JSON.parseObject(execute);
        if (!"100".equals(jsonObject.getString("code").toUpperCase())) {
            return DogTransProgress.fail(jsonObject.getString("msg"));
        }
        JSONObject data = jsonObject.getJSONObject("data");
        if (null == data) {
            return DogTransProgress.fail();
        }

        return DogTransProgress.builder()
                .docType(data.getString("docType"))
                .tid(data.getString("tid"))
                .title(data.getString("title"))
                .fromLan(data.getString("fromLan"))
                .toLan(data.getString("toLan"))
                .percent(data.getString("percent"))
                .pageCount(data.getInteger("pageCount"))
                .dataStatus(data.getString("status"))
                .dataMsg(data.getString("msg"))
                .createTime(data.getString("createTime"))
                .updateTime(data.getString("updateTime"))
                .build();
    }

    public static Response download(DogRequest request) {
        return OkUtil.instance("https://www.fanyigou.com/TranslateApi/api/downloadFile")
                .params(getParams(request))
                .method(HttpMethod.POST)
                .executeResponse();
    }

    private static Map<String, Object> getParams(DogRequest dogRequest) {
        Map<String, Object> params = new HashMap<>();
        if (null != dogRequest.getFile()) {
            ByteArrayInputStream md5Stream = null;
            try {
                md5Stream = new ByteArrayInputStream(dogRequest.getFile());
                params.put("md5", DigestUtils.md5Hex(md5Stream));
            } catch (IOException e) {
                IOUtils.close(md5Stream);
            }
        }
        if (StringUtils.isNotBlank(dogRequest.getFrom())) {
            params.put("from", dogRequest.getFrom());
        }
        if (StringUtils.isNotBlank(dogRequest.getNonceStr())) {
            params.put("nonce_str", dogRequest.getNonceStr());
        }
        if (StringUtils.isNotBlank(dogRequest.getTid())) {
            params.put("tid", dogRequest.getTid());
        }
        if (!Objects.equals(dogRequest.getDtype(), null)) {
            params.put("dtype", dogRequest.getDtype());
        }
        if (StringUtils.isNotBlank(dogRequest.getTo())) {
            params.put("to", dogRequest.getTo());
        }
        params.put("appid", dogRequest.getAppKey());
        params.put("privatekey", dogRequest.getPrivateKey());
        String token = CreateSignUtil.createSign(params);
        params.put("token", token);
        System.out.println("------------------翻译狗文件上传请求参数：" + params);
        return params;
    }

//    public static void main(String[] args) throws Exception {
//        UUID uuid = UUID.randomUUID();
//        DogRequest request = DogRequest.builder()
//                .file(FileUtil.file2byte("/Users/apple/Desktop/这是一个测试文件(1).doc"))
//                .fileName("这是一个测试文件(1).doc")
//                .from("zh")
//                .nonceStr(uuid.toString())
//                .to("en")
//                .build();
//        DogUploadResponse response = upload(request);
//        System.out.println(JSONObject.toJSON(response));
//    }

//    public static void main(String[] args) throws IOException {
//        UUID uuid = UUID.randomUUID();
//        DogRequest request = DogRequest.builder()
//                .nonceStr(uuid.toString())
//                .tid("34228137")
//                .appKey("1592993236894")
//                .privateKey("b1c182faa8e370e87087e3c06f36398b628a17f9")
//                .build();
//        DogTransProgress dogTransProgress = transProgress(request);
//        System.out.println(JSONObject.toJSON(dogTransProgress));
//    }

    public static void main(String[] args) throws IOException {
        UUID uuid = UUID.randomUUID();
        DogRequest request = DogRequest.builder()
                .nonceStr(uuid.toString())
                .dtype(3)
                .tid("34451990")
                .appKey("1592993236894")
                .privateKey("b1c182faa8e370e87087e3c06f36398b628a17f9")
                .build();
        Response download = download(request);
        FileUtil.bytes2File(download.body().bytes(), "/Users/apple/Desktop/这是一个测试.ppt");
        System.out.println(download);
    }

}
