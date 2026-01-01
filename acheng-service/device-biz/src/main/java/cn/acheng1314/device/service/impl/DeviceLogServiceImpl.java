package cn.acheng1314.device.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.AddDeviceLogDTO;
import cn.acheng1314.device.dto.DelDeviceLogDTO;
import cn.acheng1314.device.dto.DeviceLogPageDTO;
import cn.acheng1314.device.entity.DeviceLog;
import cn.acheng1314.device.mapper.DeviceLogMapper;
import cn.acheng1314.device.service.IDeviceLogService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * 设备日志记录操作
 */
@Slf4j
@Service
public class DeviceLogServiceImpl extends ServiceImpl<DeviceLogMapper, DeviceLog> implements IDeviceLogService {

    @Autowired
    private DeviceLogMapper deviceLogMapper;

    @Override
    public ResponseWrap add(AddDeviceLogDTO dto) {
        DeviceLog deviceLog = new DeviceLog();
        BeanUtils.copyProperties(dto, deviceLog);
        deviceLog.setId(UUID.randomUUID().toString().replaceAll("-", ""));
        boolean isSave = save(deviceLog);
        if (isSave) {
            return ResponseWrap.instance().initHttpCode(HttpStatus.OK, "保存成功");
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "保存失败");
    }

    @Override
    public ResponseWrap delDeviceLog(DelDeviceLogDTO dto) {
        Boolean removeTag = null;
        //删除，批量删除
        try {
            if (dto.getLogIds().size() > 1) {
                removeTag = this.remove(Wrappers.<DeviceLog>lambdaUpdate().in(DeviceLog::getId, dto.getLogIds()));
            } else {
                //单个删除
                removeTag = this.remove(Wrappers.<DeviceLog>lambdaUpdate().eq(DeviceLog::getId, dto.getLogIds().get(0)));
            }
            if (removeTag) {
                return ResponseWrap.<Boolean>instance().wrap(true, "删除设备日志成功！");
            }
        } catch (Exception e) {
            log.info("设备服务 -> 删除设备日志失败！", e);
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除设备日志失败！");
        }
        return ResponseWrap.instance().wrap(HttpStatus.OK, "删除成功！");
    }

    @Override
    public ResponseWrap<PageVo<DeviceLog>> findPage(DeviceLogPageDTO dto) {
        IPage<DeviceLog> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DeviceLog>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getDeviceTag()), DeviceLog::getDeviceTag, dto.getDeviceTag())
                        .eq(null != dto.getIsLock(), DeviceLog::getIsLock, dto.getIsLock())
                        .orderByDesc(DeviceLog::getUpdateTime)
        );
        return ResponseWrap.<DeviceLog>instance().coverToPage(page, "分页查询设备日志列表成功！");
    }
}
