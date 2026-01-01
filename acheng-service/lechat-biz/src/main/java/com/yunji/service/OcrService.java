package com.yunji.service;

import com.yunji.dto.OcrDto;

/**
 * 拍照服务
 */
public interface OcrService {

    Object commonOcr(OcrDto dto);

    Object idCardOcr(OcrDto dto);
}
