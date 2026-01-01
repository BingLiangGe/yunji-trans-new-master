package cn.acheng1314.app.controller;

import acheng1314.cn.util.SnowFlake;
import acheng1314.cn.util.WavUtil;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.app.vo.AudioFormatVO;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.IOUtils;
import org.springframework.web.bind.annotation.*;

import javax.servlet.ServletOutputStream;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

@Slf4j
@RestController
@RequestMapping("audio/format")
public class AudioFormatController {

//
//    @PostMapping("convert")
//    public void convert2Wav(@RequestBody AudioFormatVO vo, HttpServletResponse response) {
//        byte[] bytes = OkUtil.instance(vo.getUrl())
//                .method(HttpMethod.GET)
//                .executeBytes();
//
//        if (null == bytes) {
//            return;
//        }
//        response.setHeader("content-type", "application/octet-stream");
//        response.setContentType("application/octet-stream");
//        response.setHeader("Content-Disposition", "attachment; filename=" + SnowFlake.nextStrId().concat(".wav"));
//        ServletOutputStream outputStream = null;
//        try {
//            outputStream = response.getOutputStream();
//            if (vo.getUrl().contains(".wav")){
//                outputStream.write(bytes);
//                return;
//            }
//            byte[] wav = WavUtil.buildWav(bytes, 16000);
//            outputStream.write(wav);
//        }catch (IOException e){
//            log.info("音频转换失败");
//        }finally {
//            IOUtils.closeQuietly(outputStream);
//        }
//    }
}
