package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.entity.TransTtsLog;
import cn.acheng1314.trans.enums.RegionCodeEnum;
import cn.acheng1314.trans.mapper.TransTtsLogMapper;
import cn.acheng1314.trans.service.ITransLangService;
import cn.acheng1314.trans.service.ITransTtsLogService;
import cn.acheng1314.trans.vo.TransTtLogVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * tts日志服务
 */
@Service
@Slf4j
public class TransTtsLogServiceImpl extends ServiceImpl<TransTtsLogMapper, TransTtsLog> implements ITransTtsLogService {

    @Autowired
    private ITransLangService transLangService;

    @Autowired
    private ChannelCache channelCache;


    @Override
    public ResponseWrap<Boolean> add(TransTtsLogDTO dto) throws Exception {
        TransTtsLog transAsrLog = JSONObject.parseObject(JSONObject.toJSONString(dto), TransTtsLog.class);
        Boolean addResult = save(transAsrLog);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(addResult, "添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelTTSLogDTO dto) throws Exception {
        Boolean delResult = null;
        if (dto.getIds().isEmpty()) {
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败，id不能为空");
        }
        if (dto.getIds().size() > 1) {
            delResult = this.remove(Wrappers.<TransTtsLog>lambdaUpdate().in(TransTtsLog::getId, dto.getIds()));
        } else {
            delResult = this.remove(Wrappers.<TransTtsLog>lambdaUpdate().eq(TransTtsLog::getId, dto.getIds().get(0)));
        }
        if (delResult) {
            return ResponseWrap.<Boolean>instance().wrap(delResult, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTtsLogDTO dto) throws Exception {
        TransTtsLog transAsrLog = JSONObject.parseObject(JSONObject.toJSONString(dto), TransTtsLog.class);
        Boolean updateResult = this.saveOrUpdate(transAsrLog);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(updateResult, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<PageVo<TransTtLogVO>> getPageList(TtsLogPageDTO dto) {

        IPage<TransTtsLog> ttLogePage = page(new Page<>(dto.getPageNum(), dto.getPageSize())
                , Wrappers.<TransTtsLog>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getRegionType()), TransTtsLog::getRegion, dto.getRegionType())
                        .eq(StringUtils.isNotBlank(dto.getDeviceId()), TransTtsLog::getDeviceId, dto.getDeviceId())
                        .eq(null != dto.getFromId(), TransTtsLog::getFromId, dto.getFromId())
                        .eq(null != dto.getToId(), TransTtsLog::getToId, dto.getToId())
                        .orderByDesc(TransTtsLog::getCreateTime)
        );

        //没有数据直接返回
        IPage<TransTtLogVO> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        List<TransTtsLog> ttLogs = ttLogePage.getRecords();
        if (CollectionUtils.isEmpty(ttLogs)) {
            return ResponseWrap.<TransTtLogVO>instance().coverToPage(page, "查询成功！");
        }

        //查源语种和目标语种
        List<Long> fromIds = ttLogs.stream().map(TransTtsLog::getFromId).distinct().collect(Collectors.toList());
        List<Long> toIds = ttLogs.stream().map(TransTtsLog::getToId).distinct().collect(Collectors.toList());
        fromIds.addAll(toIds);
        ResponseWrap<List<TransLang>> transLangs = transLangService.findListByfromIds(fromIds);

        Map<Long, TransLang> transLangMap = new HashMap<>();
        if (null != transLangs && null != transLangs.getData()) {
            transLangs.getData().forEach(transLang -> transLangMap.put(transLang.getId(), transLang));
        }

        //查地区
        //TODO

        //遍历插入输入
        List<TransTtLogVO> voList = ttLogs.stream().map(ttLogsObj -> {
            TransTtLogVO vo = JSONObject.parseObject(JSONObject.toJSONString(ttLogsObj), TransTtLogVO.class);
            TransLang fTransLang = transLangMap.get(vo.getFromId());
            if (null != fTransLang) {
                vo.setFrom(fTransLang.getLangNameZh());
            }
            TransLang tTransLang = transLangMap.get(vo.getToId());
            if (null != tTransLang) {
                vo.setTo(tTransLang.getLangNameZh());
            }
            if (vo.getChannelId() == 0) {
                vo.setChannelName("云集");
            } else {
                TransChannel transChannel = channelCache.getTransChannel(channelCache.getChannel(vo.getChannelId().intValue()));
                if (null != transChannel) {
                    vo.setChannelName(transChannel.getChannelName());
                }
            }
            RegionCodeEnum regionCodeEnum = RegionCodeEnum.getRegionCodeEnum(vo.getRegion());
            if (null != regionCodeEnum) {
                vo.setRegion(regionCodeEnum.getDescription());
            }

            return vo;
        }).collect(Collectors.toList());

        page.setRecords(voList);
        page.setTotal(ttLogePage.getTotal());

        return ResponseWrap.<TransTtLogVO>instance().coverToPage(page, "查询成功");
    }

    @Override
    public ResponseWrap<TransTtsLog> getById(TransTTLogGetDTO ttLogGetDTO) {
        TransTtsLog transTtLog = this.getById(ttLogGetDTO.getId());
        return ResponseWrap.<TransTtsLog>instance().wrap(transTtLog, "查询成功");
    }
}
