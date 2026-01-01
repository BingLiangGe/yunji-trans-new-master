package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.dto.*;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.entity.TransDeviceConfig;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.service.ITransDeviceConfigService;
import cn.acheng1314.trans.vo.TransDeviceChannelConfigPageVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/trans/device/config")
public class TransDeviceChannelConfigController {

    @Autowired
    private ITransDeviceConfigService transDeviceChannelConfigService;

    @Autowired
    private ChannelCache channelCache;

    /**
     * 新增
     *
     * @param dto
     * @return
     */
    @PostMapping("/add")
    public ResponseWrap<Void> add(@Validated @RequestBody TransDeviceChannelConfigAddDTO dto) {
        TransDeviceConfig config = new TransDeviceConfig();
        BeanUtils.copyProperties(dto, config);
        transDeviceChannelConfigService.save(config);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 批量新增
     *
     * @param dto
     * @return
     */
    @PostMapping("/addBatch")
    public ResponseWrap<Void> addBatch(@Validated @RequestBody TransDeviceChannelConfigAddBatchDTO dto) {
        ArrayList<TransDeviceConfig> collect = dto.getConfigs().stream()
                .map(item -> {
                    TransDeviceConfig config = new TransDeviceConfig();
                    BeanUtils.copyProperties(dto, config);
                    return config;
                }).collect(
                        Collectors.collectingAndThen(
                                Collectors.toCollection(() ->
                                        new TreeSet<>(Comparator.comparing(TransDeviceConfig::getDeviceTag))
                                ), ArrayList::new
                        )
                );//去重入库
        transDeviceChannelConfigService.saveBatch(collect);
        return ResponseWrap.<Void>instance().ok();
    }


    /**
     * 删除单条
     *
     * @param dto
     * @return
     */
    @PostMapping("/del")
    public ResponseWrap<Void> del(@Validated @RequestBody TransDeviceChannelConfigDelDTO dto) {
        transDeviceChannelConfigService.remove(Wrappers.<TransDeviceConfig>lambdaQuery()
                .eq(TransDeviceConfig::getDeviceTag, dto.getDeviceTag())
        );
        return ResponseWrap.<Void>instance().ok();
    }


    /**
     * 修改
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@Validated @RequestBody TransDeviceChannelConfigUpdateDTO dto) {
        TransDeviceConfig config = new TransDeviceConfig();
        BeanUtils.copyProperties(dto, config);
        transDeviceChannelConfigService.update(config, Wrappers.<TransDeviceConfig>lambdaUpdate()
                .eq(TransDeviceConfig::getDeviceTag, dto.getDeviceTag())
        );
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 分页查询
     *
     * @param dto
     * @return
     */
    @PostMapping("/page")
    public ResponseWrap<PageVo<TransDeviceChannelConfigPageVO>> page(@Validated @RequestBody TransDeviceChannelConfigPageDTO dto) {
        IPage<TransDeviceChannelConfigPageVO> convert = transDeviceChannelConfigService.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransDeviceConfig>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getDeviceTag()), TransDeviceConfig::getDeviceTag, dto.getDeviceTag())
                        .between(null != dto.getStartTime() && null != dto.getEndTime(), TransDeviceConfig::getCreateTime, dto.getStartTime(), dto.getEndTime()))
                .convert(item -> {
                    TransDeviceChannelConfigPageVO vo = new TransDeviceChannelConfigPageVO();
                    BeanUtils.copyProperties(item, vo);
                    return vo;
                });
        return ResponseWrap.<TransDeviceChannelConfigPageVO>instance().coverToPage(convert);
    }
}
