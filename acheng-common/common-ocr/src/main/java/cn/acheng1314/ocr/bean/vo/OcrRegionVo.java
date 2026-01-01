package cn.acheng1314.ocr.bean.vo;

import java.util.List;

import lombok.Data;

@Data
public class OcrRegionVo {

	String lang;
	List<OcrLineVo> lines;
}
