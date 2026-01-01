package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.VipConfigAddDTO;
import cn.acheng1314.trans.dto.VipConfigTemporaryPageDTO;
import cn.acheng1314.trans.entity.TransVipConfigTemporary;
import cn.acheng1314.trans.vo.VipConfigTemporaryVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransVipConfigTemporaryService extends IService<TransVipConfigTemporary> {

    ResponseWrap<PageVo<VipConfigTemporaryVO>> pageList(VipConfigTemporaryPageDTO dto);

    ResponseWrap<Void> addTemporaryConfig(VipConfigAddDTO dto);
}
