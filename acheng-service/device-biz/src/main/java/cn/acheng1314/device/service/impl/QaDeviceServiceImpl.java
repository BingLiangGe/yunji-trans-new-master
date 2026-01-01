package cn.acheng1314.device.service.impl;

import cn.acheng1314.device.dto.CloudManagerMatchUserDTO;
import cn.acheng1314.device.dto.QaDeviceIcChangeDTO;
import cn.acheng1314.device.entity.DeviceIcChangeLog;
import cn.acheng1314.device.entity.QaDevice;
import cn.acheng1314.device.mapper.QaDeviceMapper;
import cn.acheng1314.device.service.ICloudManagerDeviceMatchService;
import cn.acheng1314.device.service.IDeviceIcChangeLogService;
import cn.acheng1314.device.service.IQaDeviceService;
import cn.acheng1314.system.entity.SysAdminUser;
import cn.acheng1314.system.feign.RemoteSysAdminUserService;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Slf4j
public class QaDeviceServiceImpl extends ServiceImpl<QaDeviceMapper, QaDevice> implements IQaDeviceService {

    @Autowired
    private ICloudManagerDeviceMatchService cloudManagerDeviceMatchService;

    @Autowired
    private IDeviceIcChangeLogService deviceIcChangeLogService;

    @Autowired
    private RemoteSysAdminUserService remoteSysAdminUserService;

    @Transactional(rollbackFor = Exception.class)
    @Override
    public boolean changeIc(QaDeviceIcChangeDTO dto) {

        QaDevice device = getOne(Wrappers.<QaDevice>lambdaQuery().eq(QaDevice::getBle, dto.getBle()));

        if (device == null) {
            return false;
        }

        boolean update = update(Wrappers.<QaDevice>lambdaUpdate()
                .set(QaDevice::getIc, dto.getIc())
                .set(QaDevice::getStatus, 0)
                .eq(QaDevice::getBle, dto.getBle())
        );

        if (!update) {
            return false;
        }

        DeviceIcChangeLog changeLog = new DeviceIcChangeLog();

        CloudManagerMatchUserDTO user = cloudManagerDeviceMatchService.getUserByDeviceTag(dto.getBle());
        if (null != user) {
            changeLog.setUsername(user.getUsername());
            changeLog.setPhone(user.getMobile());
            changeLog.setUserId(user.getUserId());
        }

        SysAdminUser adminUser = remoteSysAdminUserService.getAdminUserById(dto.getAdminUserId()).getData();
        if (adminUser != null) {
            changeLog.setCreatorId(adminUser.getId());
            changeLog.setCreatorAccount(adminUser.getUsername());
            changeLog.setCreatorName(adminUser.getNickname());
        }

        changeLog.setBle(dto.getBle());
        changeLog.setOldIc(device.getIc());
        changeLog.setNewIc(dto.getIc());
        changeLog.setRemark(dto.getRemark());
        deviceIcChangeLogService.save(changeLog);
        return true;
    }
}
