package cn.acheng1314.trans.websoket.v5;

import cn.acheng1314.trans.enums.LoginPlatformEnum;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class LoginPlatformFactory {
    private final Map<String, String> map = new HashMap<>();

    /**
     * 初始化构造服务，实现服务调用
     */
    @PostConstruct
    private void init() {
        /**
         * 新版 TT,TTS,ASR,ATS服务
         */
        map.put(LoginPlatformEnum.android.name(), "mobile");
        map.put(LoginPlatformEnum.ios.name(), "mobile");
        map.put(LoginPlatformEnum.linux.name(), "pc");
        map.put(LoginPlatformEnum.win.name(), "pc");
        map.put(LoginPlatformEnum.mac.name(), "pc");
        map.put(LoginPlatformEnum.web.name(), "h5");
        map.put(LoginPlatformEnum.device.name(), "device");
    }

    /**
     * 提供对外接口，实现外部调用
     *
     * @param type
     * @return
     */
    public String getService(String type) {
        return map.get(type);
    }
}
