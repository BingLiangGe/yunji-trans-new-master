package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCommonAnswerAddDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerDeleteDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerListDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerUpdateDTO;
import cn.acheng1314.trans.entity.TransCommonAnswer;
import cn.acheng1314.trans.service.ITransCommonAnswerService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("trans/common/answer")
public class TransCommonAnswerController {

    @Autowired
    private ITransCommonAnswerService transCommonAnswerService;

    @PostMapping("update")
    public ResponseWrap<Void> update(@RequestBody @Validated TransCommonAnswerUpdateDTO dto){
        return transCommonAnswerService.update(dto);
    }
    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody @Validated TransCommonAnswerAddDTO dto){
        return transCommonAnswerService.add(dto);
    }

    @PostMapping("delete")
    public ResponseWrap<Void> delete(@RequestBody @Validated TransCommonAnswerDeleteDTO dto){
        return transCommonAnswerService.delete(dto);
    }

    @PostMapping("list")
    public ResponseWrap<List<TransCommonAnswer>> list(@RequestBody @Validated TransCommonAnswerListDTO dto){
        List<TransCommonAnswer> result = transCommonAnswerService.list(Wrappers.<TransCommonAnswer>lambdaQuery()
                .eq(StringUtils.isNotBlank(dto.getQuestion()), TransCommonAnswer::getQuestion, dto.getQuestion())
                .eq(!Objects.equals(dto.getRegionId(), null), TransCommonAnswer::getRegionId, dto.getRegionId()));
        return ResponseWrap.<List<TransCommonAnswer>>instance().ok(result);
    }
}
