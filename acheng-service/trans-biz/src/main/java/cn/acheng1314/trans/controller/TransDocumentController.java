package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransDocument;
import cn.acheng1314.trans.entity.TransLangDog;
import cn.acheng1314.trans.service.ITransDocumentService;
import cn.acheng1314.trans.service.ITransLangDogService;
import cn.acheng1314.trans.vo.TransDocDetailVO;
import cn.acheng1314.trans.vo.TransLangDogVO;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

@RequestMapping("document")
@RestController
public class TransDocumentController {

    @Autowired
    private ITransDocumentService transDocumentService;

    @Autowired
    private ITransLangDogService transLangDogService;

    @PostMapping("trans")
    public ResponseWrap<TTFileResDTO> trans(@RequestBody @Validated TransDocReqDTO dto) throws Exception {
        return ResponseWrap.<TTFileResDTO>instance().ok(transDocumentService.transDoc(dto));
    }

    @PostMapping("trans/v2")
    public ResponseWrap<TTFileResDTO> transV2(@RequestBody @Validated TransDocTransDTO dto){
        return ResponseWrap.<TTFileResDTO>instance().ok(transDocumentService.transDoc(dto));
    }

    @PostMapping("/page")
    public ResponseWrap<PageVo<TransDocument>> page(@RequestBody @Validated TransDocPageDTO dto){
        return ResponseWrap.<TransDocument>instance().coverToPage(transDocumentService.page(new Page<>(dto.getPageNum(), dto.getPageSize())));
    }

    @PostMapping("/detail")
    public ResponseWrap<TransDocDetailVO> detail(@RequestBody TransDocDetailDTO dto){
        TransDocDetailVO detail = transDocumentService.detail(dto);
        return ResponseWrap.<TransDocDetailVO>instance().ok(detail);
    }

    @PostMapping("/lang")
    public ResponseWrap<List<TransLangDogVO>> lang(){
        List<TransLangDog> list = transLangDogService.list();
        TransLangDogVO transLangDogVO;
        if (CollectionUtils.isEmpty(list)){
            return ResponseWrap.<List<TransLangDogVO>>instance().initHttpCode(HttpStatus.NOT_FOUND,"语言列表不存在");
        }
        List<TransLangDogVO> result = new ArrayList<>();
        for (TransLangDog transLangDog : list) {
            transLangDogVO = new TransLangDogVO();
            transLangDogVO.setLangId(transLangDog.getLangId());
            transLangDogVO.setLangName(transLangDog.getLangNameZh());
            result.add(transLangDogVO);
        }
        return ResponseWrap.<TransLangDogVO>instance().list(result);
    }
}
