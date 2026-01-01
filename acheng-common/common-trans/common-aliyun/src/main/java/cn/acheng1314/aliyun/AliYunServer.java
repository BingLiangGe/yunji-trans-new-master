package cn.acheng1314.aliyun;

import cn.acheng1314.aliyun.enums.AliYunAsyncTransferStatusEnum;
import cn.acheng1314.aliyun.model.AliAsyncTransferResponse;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.aliyuncs.CommonRequest;
import com.aliyuncs.CommonResponse;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.alimt.model.v20181012.CreateDocTranslateTaskRequest;
import com.aliyuncs.alimt.model.v20181012.CreateDocTranslateTaskResponse;
import com.aliyuncs.alimt.model.v20181012.GetDocTranslateTaskRequest;
import com.aliyuncs.alimt.model.v20181012.GetDocTranslateTaskResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.exceptions.ServerException;
import com.aliyuncs.http.MethodType;
import com.aliyuncs.profile.DefaultProfile;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.util.stream.Collectors;

/**
 * @Title: 阿里云翻译服务类
 * @Author: X-TAN
 * @Date: 2020/6/9 20:20
 */
@Slf4j
public class AliYunServer {



}
