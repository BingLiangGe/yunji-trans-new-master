package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransVipPayRecord;
import cn.acheng1314.trans.mapper.TransVipPayRecordMapper;
import cn.acheng1314.trans.service.ITransVipPayRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("transVipPayRecordService")
public class TransVipPayRecordServiceImpl extends ServiceImpl<TransVipPayRecordMapper, TransVipPayRecord> implements ITransVipPayRecordService {
}
