package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.ServeDocPageDTO;
import cn.acheng1314.device.entity.ServeDoc;
import cn.acheng1314.device.service.IServeDocService;
import cn.acheng1314.device.vo.ServiceDocVO;
import io.swagger.annotations.Api;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/serveDoc")
@Api(description = "文档相关处理接口")
@Slf4j
public class ServeDocController {

    @Autowired
    private IServeDocService serveDocService;

    /**
     * 文档列表
     * @param dto
     * @return
     */
    @PostMapping("/getPage")
    public ResponseWrap<PageVo<ServiceDocVO>> getPage(@RequestBody ServeDocPageDTO dto) {
        return ResponseWrap.<PageVo<ServiceDocVO>>instance().ok(serveDocService.getPage(dto));
    }

    /**
     * 新增修改文档
     * @param serveDoc
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@RequestBody ServeDoc serveDoc) {
        serveDocService.saveOrUpdate(serveDoc);
        return ResponseWrap.<Void>instance().ok();
    }
}
