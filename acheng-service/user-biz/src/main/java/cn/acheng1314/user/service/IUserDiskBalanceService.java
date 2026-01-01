package cn.acheng1314.user.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.entity.UserDiskBalance;
import cn.acheng1314.user.vo.UserDiskBalanceVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IUserDiskBalanceService extends IService<UserDiskBalance> {

    /**
     * 根据设备号获取用户网盘信息
     * @param dto
     * @return
     */
    ResponseWrap<UserDiskBalanceVO> getUserDiskBalanceByDeviceTag(UserDiskBalanceQueryDTO dto);

    /**
     * 消费
     * @param dto
     * @return
     */
    ResponseWrap<Void> consume(UserDiskConsumeDTO dto);

    /**
     * 创建网盘
     * @param dto
     * @return
     */
    ResponseWrap<Void> createDisk(UserDiskCreateDTO dto);

    /**
     * 回退余额
     * @param dto
     * @return
     */
    ResponseWrap<Void> backBalance(UserDiskConsumeDTO dto);

    /**
     * 网盘扩充
     * @param dto
     * @return
     */
    ResponseWrap<Void> expandSize(UserDiskExpandDTO dto);

    /**
     * 网盘容量减少
     * @return
     */
    ResponseWrap<Void> reduceSize(UserDiskReduceDTO dto);
}
