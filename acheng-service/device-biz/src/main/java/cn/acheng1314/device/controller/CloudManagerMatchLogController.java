package cn.acheng1314.device.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.CloudManagerMatchLogAddDTO;
import cn.acheng1314.device.dto.CloudManagerMatchLogPageDTO;
import cn.acheng1314.device.entity.CloudManagerMatchLog;
import cn.acheng1314.device.service.ICloudManagerMatchLogService;
import cn.acheng1314.device.vo.CloudManagerMatchLogPageVO;
import cn.acheng1314.pay.utils.StringUtils;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("cloud/manager/match/log")
public class CloudManagerMatchLogController {

    @Autowired
    private ICloudManagerMatchLogService cloudManagerMatchLogService;

    @PostMapping("getPage")
    public ResponseWrap<PageVo<CloudManagerMatchLogPageVO>> getPage(@Validated @RequestBody CloudManagerMatchLogPageDTO dto) {
        IPage<CloudManagerMatchLogPageVO> convert = cloudManagerMatchLogService.page(new Page<>(dto.getPageNum(), dto.getPageSize())
                , Wrappers.<CloudManagerMatchLog>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getBle()), CloudManagerMatchLog::getBle, dto.getBle())
                        .eq(StringUtils.isNotBlank(dto.getIc()), CloudManagerMatchLog::getIc, dto.getIc())
                        .eq(StringUtils.isNotBlank(dto.getUsername()), CloudManagerMatchLog::getUsername, dto.getUsername())
                        .ge(dto.getStartTime() != null, CloudManagerMatchLog::getCreateTime, dto.getStartTime())
                        .le(dto.getEndTime() != null, CloudManagerMatchLog::getCreateTime, dto.getEndTime())
                        .eq(StringUtils.isNotBlank(dto.getPhone()), CloudManagerMatchLog::getPhone, dto.getPhone()))
                .convert(item -> {
                    CloudManagerMatchLogPageVO vo = new CloudManagerMatchLogPageVO();
                    vo.setBle(item.getBle());
                    vo.setIc(item.getIc().substring(0, 4) + "****" + item.getIc().substring(item.getIc().length() - 4));
                    vo.setDeviceNickName(item.getDeviceNickName());
                    vo.setDeviceTypeName(item.getDeviceTypeName());
                    vo.setPhone(item.getPhone());
                    vo.setUsername(item.getUsername());
                    vo.setCreateTime(item.getCreateTime());
                    return vo;
                });
        return ResponseWrap.<CloudManagerMatchLogPageVO>instance().coverToPage(convert);
    }

//    @PostMapping("saveLog")
//    public ResponseWrap<Void> saveLog(@Validated@RequestBody CloudManagerMatchLogAddDTO dto) {
//        CloudManagerMatchLog cloudManagerMatchLog = new CloudManagerMatchLog();
//        BeanUtils.copyProperties(dto, cloudManagerMatchLog);
//        boolean save = cloudManagerMatchLogService.save(cloudManagerMatchLog);
//        return save ? ResponseWrap.<Void>instance().ok() : ResponseWrap.<Void>instance().fail("添加失败");
//    }
}
