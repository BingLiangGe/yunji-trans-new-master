package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.GroupInfo;
import cn.acheng1314.im.mapper.GroupInfoMapper;
import cn.acheng1314.im.service.IGroupInfoService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * @author fangjiawen
 * @date 2021/1/4 14:55
 * @Description:
 */
@Service
public class GroupInfoServiceImpl extends ServiceImpl<GroupInfoMapper, GroupInfo> implements IGroupInfoService {

    @Override
    public GroupInfo getInfoByCode(String code) {
        return this.getOne(Wrappers.<GroupInfo>lambdaQuery().eq(GroupInfo::getGroupCode, code));
    }
}
