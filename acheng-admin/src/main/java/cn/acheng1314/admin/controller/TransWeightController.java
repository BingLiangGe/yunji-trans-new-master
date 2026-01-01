package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransWeightChangeDTO;
import cn.acheng1314.trans.dto.TransWeightPageDTO;
import cn.acheng1314.trans.feign.RemoteTransWeightApi;
import lombok.AllArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/7 19:50
 * @Version: 1.0
 */
@AllArgsConstructor
@RestController
@RequestMapping("trans/weight")
public class TransWeightController {

    private final RemoteTransWeightApi remoteTransWeightApi;

    /**
     * 查询权重列表
     *
     * @param dto
     * @return
     */
    @PostMapping("list")
    public ResponseWrap list(@Validated @RequestBody TransWeightPageDTO dto) {
        return remoteTransWeightApi.list(dto);
    }

    /**
     * 权重变更
     *
     * @param dto
     * @return
     */
    @PostMapping("change")
    public ResponseWrap change(@Validated @RequestBody TransWeightChangeDTO dto) {
        return remoteTransWeightApi.change(dto);
    }
}
