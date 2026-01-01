package cn.acheng1314.im.service;

import cn.acheng1314.im.entity.UserGroupShip;
import cn.acheng1314.im.vo.GroupListVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface IUserGroupShipService extends IService<UserGroupShip> {

    /**
     * 检测用户是否在群内
     *
     * @param userId    用户id
     * @param groupCode 群聊邀请码
     * @return
     */
    Boolean checkGroup(String userId, String groupCode);

    /**
     * 查询用户与群聊的关系
     *
     * @param userId  用户id
     * @param groupId 群聊id
     * @return
     */
    UserGroupShip getShip(String userId, String groupId);

    /**
     * 查询群聊下所有的群成员（包括群主）
     *
     * @param groupId 群聊id
     * @return
     */
    List<UserGroupShip> getGroupShips(String groupId);

    /**
     * 查询指定群列表 人数
     *
     * @param groupList
     * @return
     */
    List<GroupListVO> countGroups(List<String> groupList);
}
