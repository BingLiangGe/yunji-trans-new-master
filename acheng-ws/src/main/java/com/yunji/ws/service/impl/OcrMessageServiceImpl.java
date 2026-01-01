package com.yunji.ws.service.impl;

import com.yunji.ws.dto.ControlDTO;
import com.yunji.ws.pojo.Session;
import com.yunji.ws.service.IMessageService;
import org.springframework.stereotype.Service;

/**
 * ocr图像识别处理器
 */
@Service
public class OcrMessageServiceImpl implements IMessageService {
    @Override
    public void processMessage(Session session, ControlDTO message) {
    }
}
