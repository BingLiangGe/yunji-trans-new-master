package cn.acheng1314.trans.service;

import cn.acheng1314.device.entity.PayInfo;
import cn.acheng1314.trans.entity.TransVipUserInfo;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransVipUserInfoService extends IService<TransVipUserInfo> {

    void openVip(PayInfo payInfo);
}
