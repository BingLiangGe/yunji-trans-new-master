package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.pay.utils.StringUtils;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.WebSocketBinding;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.service.IWebSocketBindingService;
import cn.acheng1314.trans.vo.WSServerVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("ws/binding")
public class WebSocketBindingController {

    @Autowired
    private IWebSocketBindingService webSocketBindingService;


    @PostMapping("bind")
    public ResponseWrap<String> bind(@RequestBody WebSocketBindingAddDTO dto) {
        return webSocketBindingService.bind(dto);
    }

    @PostMapping("unBind")
    public ResponseWrap<String> unBind(@RequestBody WSBindingRemoveDTO dto) {
        return webSocketBindingService.unBind(dto);
    }

    @PostMapping("pages")
    public ResponseWrap<PageVo<WebSocketBinding>> page(@Validated @RequestBody WSBindingPageDTO dto) {
        IPage<WebSocketBinding> page = webSocketBindingService.page(new Page<>(dto.getPageNum(),
                dto.getPageSize()), Wrappers.<WebSocketBinding>lambdaQuery()
                .eq(StringUtils.isNotBlank(dto.getGroup()), WebSocketBinding::getGroupCode, dto.getGroup())
                .eq(StringUtils.isNotBlank(dto.getTopic()), WebSocketBinding::getTopic, dto.getTopic()));
        return ResponseWrap.<WebSocketBinding>instance().coverToPage(page);
    }

    @GetMapping("serverList")
    public ResponseWrap<List<WSServerVO>> serverList() {
        return ResponseWrap.<WSServerVO>instance().list(WebSocketServerEnum.getList());
    }

    @PostMapping("update")
    public ResponseWrap<String> update(@RequestBody WSBindingUpdateDTO dto) {
        webSocketBindingService.updateById(dto.getBinding());
        return ResponseWrap.<String>instance().ok();
    }

    @PostMapping("query")
    public ResponseWrap<WebSocketBinding> query(@RequestBody WSBindingQueryDTO dto) {
        return ResponseWrap.<WebSocketBinding>instance().ok(webSocketBindingService.getByServerCode(dto));
    }

}

