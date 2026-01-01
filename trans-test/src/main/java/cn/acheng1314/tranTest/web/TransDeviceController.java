package cn.acheng1314.tranTest.web;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.tranTest.config.TransServerConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test/device")
public class TransDeviceController {
//需要测试设备的一些关键接口

    @Autowired
    private TransServerConfig config;

    @GetMapping("/active")
    public ResponseWrap<String> active() {
        String result = OkUtil.instance(config.getDeviceHost().concat("/activeDevice/active"))
                .method(HttpMethod.POST)
                .params("deviceTag", config.getDeviceTag())
                .jsonPost()
                .execute();
        return ResponseWrap.<String>instance().ok(result);
    }
}
