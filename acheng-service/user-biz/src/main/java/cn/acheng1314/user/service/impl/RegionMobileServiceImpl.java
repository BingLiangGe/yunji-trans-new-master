package cn.acheng1314.user.service.impl;

import cn.acheng1314.user.entity.RegionMobile;
import cn.acheng1314.user.mapper.RegionMobileMapper;
import cn.acheng1314.user.service.IRegionMobileService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service("regionMobileService")
public class RegionMobileServiceImpl extends ServiceImpl<RegionMobileMapper, RegionMobile> implements IRegionMobileService {
}
