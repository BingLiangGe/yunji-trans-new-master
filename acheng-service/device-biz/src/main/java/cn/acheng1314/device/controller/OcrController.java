package cn.acheng1314.device.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.OcrDto;
import cn.acheng1314.device.service.OcrService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletRequest;

@RestController
@Api(value = "文字识别OCR", tags = "文字识别OCR")
@RequestMapping("/ocr")
@Slf4j
public class OcrController {

    @Autowired
    private OcrService ocrService;

    @ApiOperation(value = "通用OCR服务,图片文字识别", notes = "通用服务")
    @PostMapping("/common")
    public Object commonOcr(HttpServletRequest request, @RequestBody OcrDto dto) {
        log.info("通用OCR服务,图片文字识别开始 ");
        Object obj = ocrService.commonOcr(dto);
        log.info("通用OCR服务,图片文字识别结束 ");
        return ResponseWrap.instance().wrap(obj, "ocr识别成功！");

    }

    @ApiOperation(value = "身份证识别服务,图片文字识别", notes = "身份证识别服务")
    @PostMapping("/idcard")
    public Object idCardOcr(HttpServletRequest request, @RequestBody OcrDto dto) {
        Object obj = ocrService.idCardOcr(dto);
        return ResponseWrap.instance().wrap(obj, "身份证认证成功！");
    }
}
