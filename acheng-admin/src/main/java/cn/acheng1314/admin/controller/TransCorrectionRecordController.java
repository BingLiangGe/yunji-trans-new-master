package cn.acheng1314.admin.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCorrectionRecordPageDTO;
import cn.acheng1314.trans.dto.TransCorrectionRecordUpdateDTO;
import cn.acheng1314.trans.feign.RemoteTransCorrectionRecordApi;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/12 13:31
 */


@RestController
@RequestMapping("trans/correction/")
public class TransCorrectionRecordController {

    @Autowired
    private RemoteTransCorrectionRecordApi remoteTransCorrectionRecordApi;

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("page")
    public ResponseWrap page(@RequestBody @Validated TransCorrectionRecordPageDTO dto) {
        return remoteTransCorrectionRecordApi.page(dto);
    }

    /**
     * 修改为已处理状态
     *
     * @param dto
     * @return
     */
    @PostMapping("updateStatus")
    public ResponseWrap updateStatus(@RequestBody @Validated TransCorrectionRecordUpdateDTO dto) {
        return remoteTransCorrectionRecordApi.updateStatus(dto);
    }
}
