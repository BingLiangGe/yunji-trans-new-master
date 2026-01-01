package cn.acheng1314.trans.vo;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;

@Data
@ApiModel("所有语言支持")
public class AllSupportLangVO implements Serializable {

    private Integer id;

    private String name;

    private String img;
}
