package cn.acheng1314.trans.websoket.v1.impl.translate;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.YunjiPoolComponent;
import cn.acheng1314.trans.dto.ControlDTO;
import cn.acheng1314.trans.dto.WsMessageBindDTO;
import cn.acheng1314.trans.websoket.v1.IMessageV1Service;
import cn.acheng1314.yunji.bean.TtDTO;
import com.alibaba.fastjson.JSON;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @Title: TT服务
 * @Author: X-TAN
 * @Date: 2020/5/14 11:33
 */
@Slf4j
@Service
public class TextToTextMessageV1ServiceImpl implements IMessageV1Service {


    @Autowired
    private YunjiPoolComponent component;

    @Override
    public void processMessage(Session session, ControlDTO dto, WsMessageBindDTO bindDTO) {
        log.info("[TT] -> 请求参数 -> {}", JSON.toJSONString(dto));
        if (null == dto.getData().getFromId() || 0 == dto.getData().getFromId()) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("fromId不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getSeq())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("seq不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (null == dto.getData().getToId() || 0 == dto.getData().getToId()) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("toId不能为空！");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        if (StringUtils.isBlank(dto.getData().getData())) {
            dto.setCode(HttpStatus.BAD_REQUEST.value());
            dto.setMsg("data不能为空");
            session.sendText(JSON.toJSONString(dto));
            return;
        }
        component.tt(new TtDTO(dto.getData().getData(),
                        dto.getSeq(),
                        dto.getData().getFromId().intValue(),
                        dto.getData().getToId().intValue(),
                        dto.getAction()
                ),
                bindDTO.getDeviceTag(),
                dto.getReceiver()
        );
    }
}
