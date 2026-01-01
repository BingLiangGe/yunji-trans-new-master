package cn.acheng1314.device.service;


import cn.acheng1314.device.vo.ImResponse;

public interface IMService {

    /**
     * 指定id创建简单的用户
     *
     * @param id
     * @return
     */
    ImResponse registerImUser(String id);

    /**
     * 刷新token
     * @param accId
     * @return
     */
    ImResponse refreshToken(String accId);
}
