package cn.acheng1314.trans.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("部分语言支持")
public class SomeSupportLangVO implements Serializable {

    private Integer id;

    private String name;

    private Boolean tt;

    private Boolean tts;

    private Boolean asr;

}
