package cn.acheng1314.im.service.impl;

import cn.acheng1314.im.entity.UserGroupShip;
import cn.acheng1314.im.mapper.UserGroupShipMapper;
import cn.acheng1314.im.service.IUserGroupShipService;
import cn.acheng1314.im.vo.GroupListVO;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @author fangjiawen
 * @date 2021/1/4 15:17
 * @Description:
 */
@Service
public class UserGroupShipServiceImpl extends ServiceImpl<UserGroupShipMapper, UserGroupShip> implements IUserGroupShipService {

    @Override
    public Boolean checkGroup(String userId, String groupId) {
        UserGroupShip one = this.getOne(Wrappers.<UserGroupShip>lambdaQuery().eq(UserGroupShip::getUserId, userId)
                .eq(UserGroupShip::getGroupId, groupId));
        if (null == one)
            return false;
        return true;
    }

    @Override
    public UserGroupShip getShip(String userId, String groupId) {
        return this.getOne(Wrappers.<UserGroupShip>lambdaQuery().eq(UserGroupShip::getUserId, userId).eq(UserGroupShip::getGroupId, groupId));
    }

    @Override
    public List<UserGroupShip> getGroupShips(String groupId) {
        return this.list(Wrappers.<UserGroupShip>lambdaQuery().eq(UserGroupShip::getGroupId, groupId));
    }

    @Override
    public List<GroupListVO> countGroups(List<String> groupList) {
        return baseMapper.countGroups(groupList);
    }
}
