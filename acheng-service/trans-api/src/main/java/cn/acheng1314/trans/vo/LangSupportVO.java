package cn.acheng1314.trans.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.util.List;

@Data
@ApiModel("支持语言描述实体")
public class LangSupportVO implements Serializable {

    List<AllSupportLangVO> allSupportLangs;

    List<SomeSupportLangVO> someSupportLangs;
}
