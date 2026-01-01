package cn.acheng1314.im.mapper;

import cn.acheng1314.im.entity.UserGroupShip;
import cn.acheng1314.im.vo.GroupListVO;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;

import java.util.List;

public interface UserGroupShipMapper extends BaseMapper<UserGroupShip> {
    List<GroupListVO> countGroups(List<String> groupList);
}
