package cn.acheng1314.device.service;

import cn.acheng1314.device.dto.OcrDto;

public interface OcrService {

    Object commonOcr(OcrDto dto);

    Object idCardOcr(OcrDto dto);
}
