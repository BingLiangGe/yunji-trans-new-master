package cn.acheng1314.trans.service;

import cn.acheng1314.trans.dto.TransVipConfigDetailsDTO;
import cn.acheng1314.trans.entity.TransVipConfigDetails;
import cn.acheng1314.trans.vo.TransVipConfigDetailsVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransVipConfigDetailsService extends IService<TransVipConfigDetails> {
    TransVipConfigDetailsVO TransVipConfigDetails(TransVipConfigDetailsDTO dto);
}
