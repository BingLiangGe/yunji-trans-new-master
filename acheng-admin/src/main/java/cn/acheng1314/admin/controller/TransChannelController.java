package cn.acheng1314.admin.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransChannelDTO;
import cn.acheng1314.trans.dto.TransChannelPageDTO;
import cn.acheng1314.trans.feign.RemoteTransChannelApi;
import cn.acheng1314.trans.vo.TransChannelVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 翻译通道
 */
@RestController
@RequestMapping("/trans/channel")
public class TransChannelController {

    @Autowired
    private RemoteTransChannelApi remoteTransChannelApi;

    /**
     * 翻译源渠列表
     *
     * @param dto
     * @return
     */
    @PostMapping("page")
    @ResponseBody
    public ResponseWrap<PageVo<TransChannelVO>> listByPage(@Validated @RequestBody TransChannelPageDTO dto) {
        return remoteTransChannelApi.listByPage(dto);

    }

    /**
     * 翻译源渠信息变更
     *
     * @param dto
     * @return
     */
    @PostMapping("update")
    public ResponseWrap<String> update(@Validated @RequestBody TransChannelDTO dto) {
        return remoteTransChannelApi.update(dto);
    }
}
