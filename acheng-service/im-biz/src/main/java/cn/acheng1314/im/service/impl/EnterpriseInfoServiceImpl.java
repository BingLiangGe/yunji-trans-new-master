package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.EnterpriseInfo;
import cn.acheng1314.im.mapper.EnterpriseInfoMapper;
import cn.acheng1314.im.service.IEnterpriseInfoService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author fangjiawen
 * @date 2021/1/4 14:35
 * @Description: 企业信息服务类
 */
@Service
public class EnterpriseInfoServiceImpl extends ServiceImpl<EnterpriseInfoMapper, EnterpriseInfo> implements IEnterpriseInfoService {
}
