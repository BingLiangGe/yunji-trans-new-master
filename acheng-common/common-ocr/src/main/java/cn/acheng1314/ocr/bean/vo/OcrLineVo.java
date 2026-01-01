package cn.acheng1314.ocr.bean.vo;

import lombok.Data;

import java.io.Serializable;

@Data
public class OcrLineVo implements Serializable {
    String text;
    String lang;
    String boundingBox;
}
