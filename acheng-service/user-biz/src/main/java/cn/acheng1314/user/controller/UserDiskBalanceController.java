package cn.acheng1314.user.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.*;
import cn.acheng1314.user.service.IUserDiskBalanceService;
import cn.acheng1314.user.vo.UserDiskBalanceVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/user/disk/balance")
public class UserDiskBalanceController {

    @Autowired
    private IUserDiskBalanceService userDiskBalanceService;

    /**
     * 获取余额
     * @param dto
     * @return
     */
    @PostMapping("/getBalance")
    public ResponseWrap<UserDiskBalanceVO> getBalance(@RequestBody UserDiskBalanceQueryDTO dto) {
        return userDiskBalanceService.getUserDiskBalanceByDeviceTag(dto);
    }

    /**
     * 用户磁盘消费
     * @param dto
     * @return
     */
    @PostMapping("/consume")
    public ResponseWrap<Void> consume(@RequestBody UserDiskConsumeDTO dto) {
        return userDiskBalanceService.consume(dto);
    }

    /**
     * 用户磁盘创建
     * @param dto
     * @return
     */
    @PostMapping("/createDisk")
    public ResponseWrap<Void> createDisk(@RequestBody UserDiskCreateDTO dto) {
        return userDiskBalanceService.createDisk(dto);
    }

    /**
     * 回退磁盘余额
     * @param dto
     * @return
     */
    @PostMapping("/backBalance")
    public ResponseWrap<Void> backBalance(@RequestBody UserDiskConsumeDTO dto) {
        return userDiskBalanceService.backBalance(dto);
    }

    /**
     * 扩充磁盘大小
     * @param dto
     * @return
     */
    @PostMapping("/expandSize")
    public ResponseWrap<Void> expandSize(@RequestBody UserDiskExpandDTO dto) {
        return userDiskBalanceService.expandSize(dto);
    }

    /**
     * 减少磁盘大小
     * @param dto
     * @return
     */
    @PostMapping("/reduceSize")
    public ResponseWrap<Void> reduceSize(@RequestBody UserDiskReduceDTO dto){
        return userDiskBalanceService.reduceSize(dto);
    }

}
