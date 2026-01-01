package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.BlackListCache;
import cn.acheng1314.trans.dto.TagBlackListDTO;
import cn.acheng1314.trans.vo.TagBlackListVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/blackList")
public class BlackListController {

    @Autowired
    private BlackListCache blackListCache;

    @PostMapping("/device")
    public ResponseWrap<PageVo<TagBlackListVO>> blackList(@Validated @RequestBody TagBlackListDTO dto) {
        return ResponseWrap.<TagBlackListVO>instance().coverToPage(blackListCache.tagBlackList(dto.getPageNum(), dto.getPageSize()));
    }
}
