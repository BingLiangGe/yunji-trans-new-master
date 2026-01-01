package cn.acheng1314.trans.vo;

import cn.acheng1314.trans.entity.TransCommonAnswer;
import cn.acheng1314.trans.entity.TransCommonRegion;
import lombok.Data;

import java.util.List;

@Data
public class TransCommonAnswerListVO extends TransCommonRegion {

    //答案
    private List<TransCommonAnswer> answer;

}
