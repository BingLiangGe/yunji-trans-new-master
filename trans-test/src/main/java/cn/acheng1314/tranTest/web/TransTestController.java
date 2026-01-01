package cn.acheng1314.tranTest.web;

import acheng1314.cn.enums.AudioFormatEnum;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.tranTest.service.ReleseTestServiceImpl;
import cn.acheng1314.tranTest.service.TransTestServiceImpl;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/test/trans")
public class TransTestController {

    @Autowired
    private TransTestServiceImpl testService;

    @Autowired
    private ReleseTestServiceImpl releseTestService;

    @SneakyThrows
    @GetMapping("/asr")
    public ResponseWrap<Void> asr(@RequestParam("filePath") String filePath, @RequestParam("langId") Integer langId, @RequestParam(value = "audioFormat", required = false) String audioFormat) {
        releseTestService.asr(filePath, langId, AudioFormatEnum.getEnum(audioFormat));
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("/tts")
    public ResponseWrap<Void> tts(@RequestParam("text") String text, @RequestParam("langId") Integer langId) {
        releseTestService.tts(text, langId);
        return ResponseWrap.<Void>instance().ok();
    }

    @GetMapping("/tt")
    public ResponseWrap<Void> tt(@RequestParam("text") String text, @RequestParam("from") Integer from, @RequestParam("to") Integer to) {
        releseTestService.tt(text, from, to);
        return ResponseWrap.<Void>instance().ok();
    }

}
