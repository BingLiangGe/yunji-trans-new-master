package cn.acheng1314.trans.enums;

import lombok.Data;
import lombok.Getter;

/**
 * 常用语使用类型
 */
public enum TransCommonUseType {

    //快捷用语
    QUICK(0),
    //常用问答
    QUESTION(1);

    @Getter
    private Integer type;

    private TransCommonUseType(Integer type){
        this.type = type;
    }
}
