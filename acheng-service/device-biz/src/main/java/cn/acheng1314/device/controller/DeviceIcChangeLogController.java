package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.DeviceIcChangeLogPageDTO;
import cn.acheng1314.device.entity.DeviceIcChangeLog;
import cn.acheng1314.device.service.IDeviceIcChangeLogService;
import cn.acheng1314.device.vo.DeviceIcChangeLogPageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("device/ic/change/log")
public class DeviceIcChangeLogController {

    @Autowired
    private IDeviceIcChangeLogService deviceIcChangeLogService;

    @PostMapping("getPage")
    public ResponseWrap<PageVo<DeviceIcChangeLogPageVO>> getPage(@Validated @RequestBody DeviceIcChangeLogPageDTO dto) {
        IPage<DeviceIcChangeLogPageVO> convert = deviceIcChangeLogService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<DeviceIcChangeLog>lambdaQuery()
                        .eq(StringUtils.isNotEmpty(dto.getNewIc()), DeviceIcChangeLog::getNewIc, dto.getNewIc())
                        .eq(StringUtils.isNotEmpty(dto.getOldIc()), DeviceIcChangeLog::getOldIc, dto.getOldIc())
                        .eq(StringUtils.isNotEmpty(dto.getBle()), DeviceIcChangeLog::getBle, dto.getBle())
                        .ge(StringUtils.isNotEmpty(dto.getStartTime()), DeviceIcChangeLog::getCreateTime, dto.getStartTime())
                        .le(StringUtils.isNotEmpty(dto.getEndTime()), DeviceIcChangeLog::getCreateTime, dto.getEndTime())
        ).convert(item -> {
            DeviceIcChangeLogPageVO vo = new DeviceIcChangeLogPageVO();
            vo.setBle(item.getBle());
            vo.setOldIc(item.getOldIc());
            vo.setNewIc(item.getNewIc().substring(0, 4) + "****" + item.getNewIc().substring(item.getNewIc().length() - 4));
            vo.setBle(item.getBle());
            vo.setPhone(item.getPhone());
            vo.setUsername(item.getUsername());
            vo.setCreatorAccount(item.getCreatorAccount());
            vo.setCreatorName(item.getCreatorName());
            vo.setCreateTime(item.getCreateTime());
            return vo;
        });
        return ResponseWrap.<DeviceIcChangeLogPageVO>instance().coverToPage(convert);
    }

}


