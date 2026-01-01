package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelNoSupportDTO;
import cn.acheng1314.trans.dto.NoSupportPageDTO;
import cn.acheng1314.trans.dto.TransNoSupportDTO;
import cn.acheng1314.trans.dto.UpdateTransNoSupportDTO;
import cn.acheng1314.trans.entity.TransNoSupport;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * 区域不支持列表接口
 */
public interface ITransNoSupportService extends IService<TransNoSupport> {
    ResponseWrap<Boolean> add(TransNoSupportDTO dto) throws Exception;

    ResponseWrap<Boolean> update(UpdateTransNoSupportDTO dto) throws Exception;

    ResponseWrap<Boolean> del(DelNoSupportDTO dto) throws Exception;

    ResponseWrap<PageVo<TransNoSupport>> getPageList(NoSupportPageDTO dto);
}
