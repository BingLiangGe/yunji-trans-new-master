package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.dto.OcrDto;
import cn.acheng1314.device.service.OcrService;
import cn.acheng1314.ocr.config.YouDaoOcrConfig;
import cn.acheng1314.ocr.enums.OcrOperationVerEnum;
import cn.acheng1314.ocr.utils.YouDaoOcrUtil;
import lombok.SneakyThrows;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OcrServiceImpl implements OcrService {

    @Autowired
    private YouDaoOcrConfig youDaoOcrConfig;

    @SneakyThrows
    @Override
    public Object commonOcr(OcrDto dto) {
        if (StringUtils.isBlank(dto.getVersion())) {
            return YouDaoOcrUtil.ocrTexts(youDaoOcrConfig.getUrl(), youDaoOcrConfig.getAppKey(), youDaoOcrConfig.getAppSecretkey(), dto.getImg());
        }
        switch (OcrOperationVerEnum.getOcrOperationVerEnum(dto.getVersion())) {
            case V1:
                //最低配 只有文字
                return YouDaoOcrUtil.ocrTexts(youDaoOcrConfig.getUrl(), youDaoOcrConfig.getAppKey(), youDaoOcrConfig.getAppSecretkey(), dto.getImg());
            case V2:
                //普通版本，有文字和整句文字的坐标
                return YouDaoOcrUtil.ocrLines(youDaoOcrConfig.getUrl(), youDaoOcrConfig.getAppKey(), youDaoOcrConfig.getAppSecretkey(), dto.getImg());
            case V3:
                //高级版本，有所有文字和所有文字的坐标
                return YouDaoOcrUtil.ocrAll(youDaoOcrConfig.getUrl(), youDaoOcrConfig.getAppKey(), youDaoOcrConfig.getAppSecretkey(), dto.getImg());
            default: {
                return YouDaoOcrUtil.ocrTexts(youDaoOcrConfig.getUrl(), youDaoOcrConfig.getAppKey(), youDaoOcrConfig.getAppSecretkey(), dto.getImg());
            }
        }
    }

    @Override
    public Object idCardOcr(OcrDto ocr) {
        // TODO Auto-generated method stub
        return null;
    }

}
