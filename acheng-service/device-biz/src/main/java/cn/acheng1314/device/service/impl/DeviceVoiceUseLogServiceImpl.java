package cn.acheng1314.device.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.constant.BalanceOperationEnum;
import cn.acheng1314.device.dto.voice.AddVoiceUseDTO;
import cn.acheng1314.device.dto.voice.VoiceUseLogPageDTO;
import cn.acheng1314.device.entity.DeviceVoiceUseLog;
import cn.acheng1314.device.mapper.DeviceVoiceUseLogMapper;
import cn.acheng1314.device.service.IDeviceVoiceUseLogService;
import cn.acheng1314.device.utils.UuidUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Transactional(rollbackFor = Exception.class)
@Service
public class DeviceVoiceUseLogServiceImpl extends ServiceImpl<DeviceVoiceUseLogMapper, DeviceVoiceUseLog> implements IDeviceVoiceUseLogService {

    /**
     * 分页查询语音使用记录
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<DeviceVoiceUseLog>> findPage(VoiceUseLogPageDTO dto) {
        IPage<DeviceVoiceUseLog> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DeviceVoiceUseLog>lambdaQuery()
                        .eq(DeviceVoiceUseLog::getBalanceId, dto.getBalanceId())
                        .eq(DeviceVoiceUseLog::getOperation, BalanceOperationEnum.REDUCE.getCode())
                        .eq(StringUtils.isNotBlank(dto.getFromName()), DeviceVoiceUseLog::getFromName, dto.getFromName())
                        .eq(StringUtils.isNotBlank(dto.getToName()), DeviceVoiceUseLog::getToName, dto.getToName())
                        .ge(null != dto.getBeginTime(), DeviceVoiceUseLog::getCreateTime, dto.getBeginTime())
                        .le(null != dto.getEndTime(), DeviceVoiceUseLog::getCreateTime, dto.getEndTime())
                        .orderByDesc(DeviceVoiceUseLog::getCreateTime)
        );
        List<DeviceVoiceUseLog> records = page.getRecords();
        if (CollectionUtils.isEmpty(records)) {
            return ResponseWrap.<DeviceVoiceUseLog>instance().coverToPage(page, "查询语音包成功！");
        }
        BigDecimal bigDecimal = new BigDecimal(60);
        records.forEach(uselog -> {
            BigDecimal voiceTime = uselog.getVoiceTime();
            if (null != voiceTime) {
                uselog.setVoiceTime(voiceTime.divide(bigDecimal, 2, RoundingMode.HALF_UP));
            }
        });
        return ResponseWrap.<DeviceVoiceUseLog>instance().coverToPage(page, "分页查询语音使用记录成功！");
    }

    /**
     * 添加语音包使用记录
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<DeviceVoiceUseLog> addUseLog(AddVoiceUseDTO dto) {
        DeviceVoiceUseLog log = new DeviceVoiceUseLog();
        log.setId(UuidUtils.getUUID());
        BeanUtils.copyProperties(dto, log);
        this.save(log);
        return ResponseWrap.<DeviceVoiceUseLog>instance().wrap(log, "添加语音包使用记录成功");
    }
}
