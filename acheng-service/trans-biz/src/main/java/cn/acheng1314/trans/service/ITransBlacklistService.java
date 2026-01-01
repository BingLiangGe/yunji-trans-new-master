package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AddTransBlacklist;
import cn.acheng1314.trans.dto.DelTransBlacklistDTO;
import cn.acheng1314.trans.dto.TransBlacklistPageDTO;
import cn.acheng1314.trans.dto.UpdateTransBlacklist;
import cn.acheng1314.trans.entity.TransBlacklist;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransBlacklistService extends IService<TransBlacklist> {
    TransBlacklist getBlacklistByIpAndLock(String ip, boolean isLack);

    TransBlacklist getBlacklistByIp(String ip);

    ResponseWrap<TransBlacklist> addBlacklist(AddTransBlacklist dto);

    ResponseWrap<Boolean> delByIds(DelTransBlacklistDTO dto);

    ResponseWrap<TransBlacklist> updateByIdAndIsLock(UpdateTransBlacklist dto);

    ResponseWrap<PageVo<TransBlacklist>> findPage(TransBlacklistPageDTO dto);
}
