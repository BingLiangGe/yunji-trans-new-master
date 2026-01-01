package cn.acheng1314.trans.websoket.v5.service.responseSend;

import cn.acheng1314.trans.dto.ws.v5.RASRControlDTO;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheComponentV5;
import cn.acheng1314.trans.websoket.v5.component.RequestCacheModelV5;
import cn.acheng1314.trans.websoket.v5.service.ResponseSendService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RAsrResponseServiceImpl implements ResponseSendService {

    @Autowired
    private RequestCacheComponentV5 requestCacheComponentV5;

    @Override
    public void responseSend(String seq, String message) {
        JSONObject response = JSON.parseObject(message);
        Integer code = response.getInteger("code");
        String msg = response.getString("msg");
        String data = response.getString("data");
        RequestCacheModelV5 cacheModel = requestCacheComponentV5.getCacheIfPresent(seq);
        if (null == cacheModel) return;
        RASRControlDTO dto = JSONObject.parseObject(cacheModel.getModel(), RASRControlDTO.class);
        if (data != null) {
            //获取请求参数
            dto.setData(data);
            dto.setStep(response.getString("step"));
            String[] s = dto.getSeq().split("_");
            if (s.length >= 2) dto.setSeq(String.format("%s_%s_%s", s[0], s[1], response.getString("seq")));
        }
        dto.setMsg(msg);
        dto.setCode(code);
        cacheModel.getSession().sendText(dto.toJSONString());
    }
}
