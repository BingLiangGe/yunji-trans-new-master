package cn.acheng1314.user.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.util.DateUtil;
import cn.acheng1314.device.dto.DoDeviceTypeDTO;
import cn.acheng1314.device.feign.RemoteDeviceTypeApi;
import cn.acheng1314.user.dto.LoginFailedRecordAddDTO;
import cn.acheng1314.user.dto.LoginFailedRecordPageDTO;
import cn.acheng1314.user.entity.CloudManagerFeedback;
import cn.acheng1314.user.mapper.CloudManagerFeedbackMapper;
import cn.acheng1314.user.service.ICLoudManagerFeedbackService;
import cn.acheng1314.user.vo.CloudManagerFeedbackVo;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service("cLoudManagerLoginFailedRecordService")
public class ICloudManagerLoginFailedRecordServiceImpl extends ServiceImpl<CloudManagerFeedbackMapper, CloudManagerFeedback> implements ICLoudManagerFeedbackService {

    @Autowired
    private RemoteDeviceTypeApi remoteDeviceTypeApi;

    @Override
    public PageVo<CloudManagerFeedbackVo> getPage(LoginFailedRecordPageDTO dto) {
        //构建分页查询
        Long endPageSize = dto.getPageNum() * dto.getPageSize().longValue();
        Long startPageSize = (dto.getPageNum() - 1) * dto.getPageSize().longValue();
        LocalDateTime startDateTime = null;
        LocalDateTime endDateTime = null;
        if(dto.getStartDate() != null){
            startDateTime = DateUtil.parseDateStartTime(dto.getStartDate());
        }
        if(dto.getEndDate() != null){
            endDateTime = DateUtil.parseDateEndTime(dto.getEndDate());
        }
        //查询列表
        List<CloudManagerFeedback> list = baseMapper.queryList(dto.getDeviceTag(), dto.getDeviceType(), dto.getStatus(), dto.getType(),
                endPageSize, startPageSize, startDateTime, endDateTime);
        //获取设备型号 返回VO
        List<CloudManagerFeedbackVo> collect = list.stream().map(this::getDeviceTag).collect(Collectors.toList());
        //封装为Page返回对象
        PageVo<CloudManagerFeedbackVo> pageVo = new PageVo<>();
        pageVo.setData(collect);
        pageVo.setPageNum(Long.valueOf(dto.getPageNum()));
        pageVo.setPageSize(Long.valueOf(dto.getPageSize()));
        //总数
        pageVo.setTotal(baseMapper.queryListCount(dto.getDeviceTag(), dto.getDeviceType(), dto.getStatus(), dto.getType(), startDateTime, endDateTime));
        return pageVo;
    }

    @Override
    public CloudManagerFeedbackVo getInfoById(LoginFailedRecordAddDTO dto) {
        CloudManagerFeedback one = this.getOne(Wrappers.<CloudManagerFeedback>lambdaQuery().eq(CloudManagerFeedback::getId, dto.getId()));
        return getDeviceTag(one);
    }

    //获取设备型号
    private CloudManagerFeedbackVo getDeviceTag(CloudManagerFeedback feedback) {
        CloudManagerFeedbackVo cloudManagerFeedbackVo = new CloudManagerFeedbackVo();
        BeanUtils.copyProperties(feedback, cloudManagerFeedbackVo);
        if (StringUtils.isEmpty(feedback.getDeviceTag()))
            return cloudManagerFeedbackVo;

        cloudManagerFeedbackVo.setDeviceTypeName(remoteDeviceTypeApi.getDeviceTypeByTag(DoDeviceTypeDTO.builder()
                .deviceTag(feedback.getDeviceTag())
                .build())
                .getData()
                .getName());
        return cloudManagerFeedbackVo;
    }

}
