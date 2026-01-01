package cn.acheng1314.device.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.constant.BalanceOperationEnum;
import cn.acheng1314.device.dto.skydrive.AddSkydriveUseDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveUseLogPageDTO;
import cn.acheng1314.device.entity.DeviceSkydriveUseLog;
import cn.acheng1314.device.mapper.DeviceSkydriveUseLogMapper;
import cn.acheng1314.device.service.IDeviceSkydriveUseLogService;
import cn.acheng1314.device.utils.UuidUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Transactional(rollbackFor = Exception.class)
@Service
public class DeviceSkydriveUseLogServiceImpl extends ServiceImpl<DeviceSkydriveUseLogMapper, DeviceSkydriveUseLog> implements IDeviceSkydriveUseLogService {

    /**
     * 分页查询网盘使用记录
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<DeviceSkydriveUseLog>> findPage(SkydriveUseLogPageDTO dto) {
        IPage<DeviceSkydriveUseLog> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DeviceSkydriveUseLog>lambdaQuery()
                        .eq(DeviceSkydriveUseLog::getBalanceId, dto.getBalanceId())
                        .eq(DeviceSkydriveUseLog::getOperation, BalanceOperationEnum.REDUCE.getCode())
                        .eq(StringUtils.isNotBlank(dto.getFileType()), DeviceSkydriveUseLog::getFileType, dto.getFileType())
                        .eq(StringUtils.isNotBlank(dto.getLanguage()), DeviceSkydriveUseLog::getLanguage, dto.getLanguage())
                        .ge(null != dto.getBeginTime(), DeviceSkydriveUseLog::getCreateTime, dto.getBeginTime())
                        .le(null != dto.getEndTime(), DeviceSkydriveUseLog::getCreateTime, dto.getEndTime())
                        .orderByDesc(DeviceSkydriveUseLog::getCreateTime)
        );
        return ResponseWrap.<DeviceSkydriveUseLog>instance().coverToPage(page, "分页查询网盘使用记录成功");
    }

    /**
     * 添加网盘使用记录
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<DeviceSkydriveUseLog> addSkydriveUse(AddSkydriveUseDTO dto) {
        DeviceSkydriveUseLog log = new DeviceSkydriveUseLog();
        BeanUtils.copyProperties(dto, log);
        log.setId(UuidUtils.getUUID());
        this.save(log);
        return ResponseWrap.<DeviceSkydriveUseLog>instance().wrap(log, "添加网盘使用记录成功");
    }
}
