package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCorrectionRecordAddDTO;
import cn.acheng1314.trans.dto.TransCorrectionRecordPageDTO;
import cn.acheng1314.trans.dto.TransCorrectionRecordUpdateDTO;
import cn.acheng1314.trans.entity.TransCorrectionRecord;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.service.ITransCorrectionService;
import cn.acheng1314.trans.vo.TransCorrectionRecordPageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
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
    private ITransCorrectionService transCorrectionService;

    /**
     * 添加翻译修正待处理记录
     *
     * @param dto
     * @return
     */
    @PostMapping("add")
    public ResponseWrap<Boolean> add(@RequestBody @Validated TransCorrectionRecordAddDTO dto) {
        dto.getRecords().forEach(item -> {
            String transLogId = transCorrectionService.getTransLogId(item.getSeq(), TranslationModeEnum.getTranslationMode(item.getType()));
            TransCorrectionRecord record = new TransCorrectionRecord();
            record.setLogId(transLogId);
            record.setType(item.getType());
            transCorrectionService.save(record);
        });
        return ResponseWrap.<Boolean>instance().ok();
    }

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("page")
    public ResponseWrap<PageVo<TransCorrectionRecordPageVO>> page(@RequestBody @Validated TransCorrectionRecordPageDTO dto) {
        IPage<TransCorrectionRecord> page = transCorrectionService.page(new Page<>(dto.getPageNum(), dto.getPageSize()), Wrappers.<TransCorrectionRecord>lambdaQuery()
                .between(null != dto.getCreateTimeStart() && null != dto.getCreateTimeEnd(), TransCorrectionRecord::getCreateTime, dto.getCreateTimeStart(), dto.getCreateTimeEnd())
                .between(null != dto.getUpdateTimeStart() && null != dto.getUpdateTimeEnd(), TransCorrectionRecord::getUpdateTime, dto.getUpdateTimeStart(), dto.getUpdateTimeEnd())
                .orderByDesc(TransCorrectionRecord::getCreateTime)
        );
        IPage<TransCorrectionRecordPageVO> convert = page.convert(item -> {
            String[] transLogText = transCorrectionService.getTransLogText(item.getLogId(), TranslationModeEnum.getTranslationMode(item.getType()));
            TransCorrectionRecordPageVO pageVO = new TransCorrectionRecordPageVO();
            pageVO.setId(item.getId());
            pageVO.setLogId(item.getLogId());
            pageVO.setCreateTime(item.getCreateTime());
            pageVO.setUpdateTime(item.getUpdateTime());
            pageVO.setSoucreContent(transLogText[0]);
            pageVO.setTargetContent(transLogText[1]);
            pageVO.setType(item.getType());
            pageVO.setStatus(item.getStatus());
            return pageVO;
        });
        return ResponseWrap.<TransCorrectionRecordPageVO>instance().coverToPage(convert, "SUCCESS");
    }

    /**
     * 修改为已处理状态
     *
     * @param dto
     * @return
     */
    @PostMapping("updateStatus")
    public ResponseWrap<Boolean> updateStatus(@RequestBody @Validated TransCorrectionRecordUpdateDTO dto) {
        transCorrectionService.update(Wrappers.<TransCorrectionRecord>lambdaUpdate()
                .set(TransCorrectionRecord::getStatus, Boolean.TRUE)
                .eq(TransCorrectionRecord::getId, dto.getId()));
        return ResponseWrap.<Boolean>instance().ok();
    }
}
