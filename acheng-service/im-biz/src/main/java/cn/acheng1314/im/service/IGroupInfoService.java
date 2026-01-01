package cn.acheng1314.im.service;

import cn.acheng1314.im.entity.GroupInfo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IGroupInfoService extends IService<GroupInfo> {

    /**
     * 根据群聊编码获取群聊信息
     *
     * @param code
     * @return
     */
    GroupInfo getInfoByCode(String code);

}
