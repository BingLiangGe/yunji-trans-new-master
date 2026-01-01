package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransCityRecord;
import cn.acheng1314.trans.mapper.TransCityRecordMapper;
import cn.acheng1314.trans.service.ITransCityRecordService;
import cn.acheng1314.trans.service.ITransCountryRecordService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class TransCityRecordServiceImpl extends ServiceImpl<TransCityRecordMapper, TransCityRecord> implements ITransCityRecordService {
}
