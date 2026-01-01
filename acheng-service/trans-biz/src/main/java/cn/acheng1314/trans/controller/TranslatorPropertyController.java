package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.cache.ChannelCache;
import cn.acheng1314.trans.cache.listener.PropertyExpiredListener;
import cn.acheng1314.trans.dto.TransPropertyDTO;
import cn.acheng1314.trans.dto.TransPropertyPageDTO;
import cn.acheng1314.trans.entity.TransChannel;
import cn.acheng1314.trans.entity.TransProperty;
import cn.acheng1314.trans.enums.TranslationModeEnum;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.mapper.TransChannelMapper;
import cn.acheng1314.trans.service.ITransPropertyService;
import cn.acheng1314.trans.translation.common.model.params.ChannelParamsAdapter;
import cn.acheng1314.trans.vo.TransPropertyVO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/4/16 16:01
 */
@Slf4j
@RestController
@RequestMapping("trans/property")
public class TranslatorPropertyController {

    @Autowired
    private ITransPropertyService transPropertyService;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private PropertyExpiredListener propertyExpiredListener;

    @Autowired
    private TransChannelMapper transChannelMapper;

    /**
     * 根据id查询详情
     *
     * @param jsonObject
     * @return
     */
    @PostMapping("/getById")
    public ResponseWrap<TransProperty> getById(@Validated @RequestBody JSONObject jsonObject) {
        Integer id = jsonObject.getInteger("id");
        TransProperty transProperty = transPropertyService.selectById(id);
        if (null == transProperty) {
            return ResponseWrap.<TransProperty>instance().initHttpCode(HttpStatus.BAD_REQUEST, "id错误，查询不到详情");
        }
        return ResponseWrap.<TransProperty>instance().wrap(transProperty, "成功");
    }

    @PostMapping("page")
    public ResponseWrap<PageVo<TransPropertyVO>> listByPage(@Validated @RequestBody TransPropertyPageDTO dto) {
        List<TransChannel> transChannelsModels = transChannelMapper.selectList(null);
        Map<Integer, List<TransChannel>> collect = transChannelsModels.stream().collect(Collectors.groupingBy(TransChannel::getId));
        IPage<TransProperty> transPropertyIPage = transPropertyService.pageList(dto);

        IPage<TransPropertyVO> convert = transPropertyIPage.convert(property -> {
            TransPropertyVO transPropertyVO = JSON.parseObject(JSON.toJSONString(property), TransPropertyVO.class);
            String channelName = collect.get(transPropertyVO.getChannelId()).stream().findFirst().get().getChannelName();
            transPropertyVO.setChannelName(channelName);
            return transPropertyVO;
        });

        return ResponseWrap.<TransPropertyVO>instance().coverToPage(convert, "获取分页数据成功！");
    }

    /**
     * 添加配置
     *
     * @param request
     * @return
     */
    @PostMapping("add")
    public ResponseWrap<String> add(@Validated @RequestBody TransPropertyDTO request) {

        //参数校验
        ResponseWrap<String> responseWrap = checkParams(request);
        if (null != responseWrap) {
            return responseWrap;
        }

        //有效期校验
        ResponseWrap<String> error = checkExpire(request);
        if (null != error) return error;

        TransProperty model = convertModel(request);
        transPropertyService.add(model);

        //设置服务源有效期到期监听
        propertyExpiredListener.expire(model);

        return ResponseWrap.<String>instance().ok(null, "成功");
    }

    /**
     * 修改配置
     *
     * @param request
     * @return
     */
    @PostMapping("update")
    public ResponseWrap<String> update(@Validated @RequestBody TransPropertyDTO request) {
        //参数校验
        if (request.getId() == null || request.getId() == 0) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, "id为空");
        }
        ResponseWrap<String> responseWrap = checkParams(request);
        if (null != responseWrap) {
            return responseWrap;
        }

        TransProperty model = convertModel(request);

        ResponseWrap<String> error = checkExpire(request);
        if (null != error) return error;

        transPropertyService.update(model);

        //设置服务源有效期到期监听
        propertyExpiredListener.expire(model);

        return ResponseWrap.<String>instance().ok(null, "成功");
    }

    /**
     * 删除配置
     *
     * @param request
     * @return
     */
    @PostMapping("del")
    public ResponseWrap<String> del(@Validated @RequestBody JSONObject request) {
        JSONArray jsonArray = request.getJSONArray("ids");

        if (jsonArray == null || jsonArray.size() == 0) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, "id列表为空或者为0，删除失败");
        }

        List<Integer> ids = jsonArray.stream().map(item -> Integer.parseInt(item.toString())).collect(Collectors.toList());

        ids.forEach(id -> transPropertyService.deleteById(id));

        return ResponseWrap.<String>instance().ok(null, "成功");
    }

    /**
     * 获取配置字段
     *
     * @param jsonObject
     * @return
     */
    @PostMapping("getField")
    public ResponseWrap<List<String>> getField(@RequestBody JSONObject jsonObject) {
        Integer channelId = jsonObject.getInteger("channelId");
        String name = jsonObject.getString("name");
        TranslatorNameEnum translatorName = channelCache.getChannel(channelId);
        return ResponseWrap.<List<String>>instance().wrap(ChannelParamsAdapter.getChannelParamsKeys(translatorName, TranslationModeEnum.getTranslationMode(name)), "成功");
    }

    /**
     * 请求实体转换为数据库实体
     *
     * @param request
     * @return
     */
    private TransProperty convertModel(TransPropertyDTO request) {
        return TransProperty.builder()
                .id(request.getId())
                .channelId(request.getChannelId())
                .data(request.getData())
                .name(request.getName())
                .expiredTime(request.getExpiredTime())
                .updateTime(LocalDateTime.now())
                .status(request.getStatus())
                .build();
    }

    /**
     * 检查过期时间
     *
     * @param request
     * @return
     */
    private ResponseWrap<String> checkExpire(TransPropertyDTO request) {
        LocalDateTime localDateTime = request.getExpiredTime().atTime(0, 0, 0);
        long expiredTimes = localDateTime.toInstant(ZoneOffset.of("+8")).toEpochMilli();
        if (expiredTimes <= System.currentTimeMillis()) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, "过期日期必须超过当前日期");
        }
        return null;
    }

    /**
     * 添加或者修改配置的参数校验
     *
     * @param request
     * @return
     */
    private ResponseWrap<String> checkParams(TransPropertyDTO request) {
        if (request.getName().equals(TranslationModeEnum.ASR.name()) && channelCache.getChannel(request.getChannelId()).equals(TranslatorNameEnum.GOOGLE)) {
            if (!"{}".equals(request.getData())) {
                return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, "【ASR】【GOOGLE】的参数值必须为 \"{}\"");
            }
            return null;
        }
        //可以给参数设置为空
        if (StringUtils.isBlank(request.getData())) {
            return null;
        }
        JSONObject channelParamsJson;
        //是否为JSON判断
        try {
            channelParamsJson = JSONObject.parseObject(request.getData());
        } catch (Exception e) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, "jsonParams非json字符串");
        }
        TranslatorNameEnum translatorName = channelCache.getChannel(request.getChannelId());
        List<String> channelParamsKeys = ChannelParamsAdapter.getChannelParamsKeys(translatorName, TranslationModeEnum.getTranslationMode(request.getName()));
        //参数校验
        List<String> nullFiled = channelParamsKeys.stream().filter(item -> null == channelParamsJson.get(item)).collect(Collectors.toList());
        if (nullFiled.size() > 0) {
            return ResponseWrap.<String>instance().initHttpCode(HttpStatus.BAD_REQUEST, JSON.toJSONString(nullFiled).concat("所示字段非法"));
        }
        return null;
    }
}
