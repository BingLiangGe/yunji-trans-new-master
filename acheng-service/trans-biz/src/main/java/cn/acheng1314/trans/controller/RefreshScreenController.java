package cn.acheng1314.trans.controller;

import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.components.SessionComponent;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @author snh
 * @description: TODO 刷新投屏码
 * @date 2022/3/31
 */

@Slf4j
@RequestMapping("/screen")
@RestController
public class RefreshScreenController {

    @Autowired
    private SessionComponent sessionComponent;


    @PostMapping("/refresh/{masterDevice}")
    public boolean refreshScreen(@PathVariable(name = "masterDevice") String masterDevice){
        log.info("设备解绑，投屏下线. master：{}", masterDevice);
        Session screenSession = sessionComponent.getScreenSession(masterDevice);
        if(screenSession!=null && screenSession.isActive()){
            log.info("开始往投屏H5发送消息");
            JSONObject screenObj=new JSONObject();
            screenObj.put("code", 203);
            screenObj.put("msg", "投屏码已更新");
            screenSession.sendText(screenObj.toJSONString());
            screenSession.close();
            //下线并删除投屏 Session 缓存
            sessionComponent.offlineScreen(masterDevice);
            return true;
        }
        log.info("投屏主动下线失败，投屏session离线：{}", masterDevice);
        return false;
    }

    @PostMapping("/refreshContent/{masterDevice}")
    public boolean refreshContent(@PathVariable(name = "masterDevice") String masterDevice){
        Session screenSession = sessionComponent.getScreenSession(masterDevice);
        if(screenSession!=null){
            JSONObject screenObj=new JSONObject();
            screenObj.put("code", 303);
            screenObj.put("msg", "投屏信息已刷新");
            screenSession.sendText(screenObj.toJSONString());
            return true;
        }
        return false;
    }

}
