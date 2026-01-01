package cn.acheng1314.sms.utils;

import cn.acheng1314.sms.config.AliyunSmsProperty;
import cn.acheng1314.sms.dto.AliSmsDTO;
import com.aliyuncs.DefaultAcsClient;
import com.aliyuncs.IAcsClient;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsRequest;
import com.aliyuncs.dysmsapi.model.v20170525.SendSmsResponse;
import com.aliyuncs.exceptions.ClientException;
import com.aliyuncs.exceptions.ServerException;
import com.aliyuncs.profile.DefaultProfile;
import com.aliyuncs.profile.IClientProfile;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;

/**
 * 阿里短信工具
 */
@Slf4j
public final class AliyunSmsUtil {

    /**
     * 短信验证码
     *
     * @param dto
     * @param aliyunSmsProperty
     * @return
     */
    public static String sendCode(AliSmsDTO dto, AliyunSmsProperty aliyunSmsProperty) {

        //调用阿里的短信通道发送消息，通过不同签名与模板

        //可自助调整超时时间
        System.setProperty("sun.net.client.defaultConnectTimeout", "10000");
        System.setProperty("sun.net.client.defaultReadTimeout", "10000");

        //初始化acsClient
        IClientProfile profile = DefaultProfile.getProfile(aliyunSmsProperty.getRegion(), aliyunSmsProperty.getAccessKeyId(), aliyunSmsProperty.getAccessKeySecret());
        DefaultProfile.addEndpoint(aliyunSmsProperty.getRegion(), aliyunSmsProperty.getProduct(), aliyunSmsProperty.getDomain());
        String randomNum = RandomCodeUtil.createRandomNum(6);
        Long currentTime = System.currentTimeMillis();
        Long exp = currentTime + aliyunSmsProperty.getExpirationTime();


        IAcsClient acsClient = new DefaultAcsClient(profile);
        //组装请求对象-具体描述见控制台-文档部分内容
        SendSmsRequest request = new SendSmsRequest();
        request.setPhoneNumbers(dto.getMobile());
        //必填:你在签名管理里的内容
        request.setSignName(dto.getBodySign());
        //必填:短信模板-可在短信控制台中找到，你模板管理里的模板编号
        request.setTemplateCode(dto.getTemplate());
        //可选:模板中的变量替换JSON串,如模板内容为"亲爱的${name},您的验证码为${code}"时,此处的值为
        request.setTemplateParam("{\"code\":\"" + randomNum + "\"}");

        //选填-上行短信扩展码(无特殊需求用户请忽略此字段)
        //request.setSmsUpExtendCode("90997");
        //可选:outId为提供给业务方扩展字段,最终在短信回执消息中将此值带回给调用者
        //request.setOutId("yourOutId");

        //hint 此处可能会抛出异常，注意catch

        //todo 不真实发送短信
        /*SendSmsResponse sendSmsResponse = null;
        try {
            sendSmsResponse = acsClient.getAcsResponse(request);
        } catch (ServerException e) {
            log.error("阿里云短信息失败--->{}", e);

        } catch (ClientException e) {
            log.error("阿里云短息失败--->{}", e);

        }
        //获取发送状态
        String code = sendSmsResponse.getCode();
        if (!StringUtils.isEmpty(code) && code.equalsIgnoreCase("OK")) {
            return randomNum;

        }
        return null;*/

        return randomNum;
    }
}
