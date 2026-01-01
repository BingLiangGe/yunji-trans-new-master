package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.region.dto.GetRegionDTO;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.entity.*;
import cn.acheng1314.trans.enums.TransCommonUseType;
import cn.acheng1314.trans.mapper.TransCommonRegionMapper;
import cn.acheng1314.trans.service.*;
import cn.acheng1314.trans.vo.TransCommonAnswerListVO;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TransCommonRegionServiceImpl extends ServiceImpl<TransCommonRegionMapper, TransCommonRegion> implements ITransCommonRegionService {

    @Autowired
    private ITransCommonSystemService transCommonSystemService;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private ITransLangService transLangService;

    @Autowired
    private ITransCommonAnswerService transCommonAnswerService;

    @Override
    @SneakyThrows
    public ResponseWrap list(TransCommonSystemDTO dto) {
        Region region = getByDeviceTag(dto);
        dto.setRegionId(Long.valueOf(region.getId()));

        List<TransCommonRegion> regions = this.list(Wrappers.<TransCommonRegion>lambdaQuery()
                .eq(TransCommonRegion::getFromId, dto.getFromId())
                .eq(TransCommonRegion::getRegionId, dto.getRegionId())
                .eq(TransCommonRegion::getUseType, dto.getUseType()));
        List<TransCommonSystem> systems = transCommonSystemService.list(Wrappers.<TransCommonSystem>lambdaQuery()
                .eq(TransCommonSystem::getFromId, dto.getFromId())
                .eq(TransCommonSystem::getRegionId, dto.getRegionId())
                .eq(TransCommonSystem::getUseType, dto.getUseType()));

        HashMap<String, Object> result = new HashMap<>();
        result.put("regionList",regions);
        result.put("systemList",systems);

        //如果是常用回答，则去找答案
        if (Objects.equals(dto.getUseType(), TransCommonUseType.QUESTION.getType())){
            result.put("regionList",getAnswer(regions));
            result.put("systemList",getAnswer(systems.stream().map(system -> JSONObject.parseObject(JSONObject.toJSONString(system), TransCommonRegion.class)).collect(Collectors.toList())));
        }

        return ResponseWrap.instance().wrap(result, "查询成功");
    }

    /**
     *获取常用问答回答
     */
    private List<TransCommonAnswerListVO> getAnswer(List<TransCommonRegion> list){
        return list.stream().map(transCommonRegion -> {
            TransCommonAnswerListVO transCommonAnswerListVO = JSONObject.parseObject(JSONObject.toJSONString(transCommonRegion), TransCommonAnswerListVO.class);
            transCommonAnswerListVO.setAnswer(transCommonAnswerService.list(Wrappers.<TransCommonAnswer>lambdaQuery()
                    .eq(TransCommonAnswer::getQuestion, transCommonAnswerListVO.getTransContent())));
            return transCommonAnswerListVO;
        }).collect(Collectors.toList());
    }


    @Override
    public ResponseWrap<PageVo<TransCommonAnswerListVO>> pageList(TransCommonSystemDTO dto) {
        IPage<TransCommonRegion> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransCommonRegion>lambdaQuery()
                        .eq(!Objects.equals(dto.getFromId(), null), TransCommonRegion::getFromId, dto.getFromId())
                        .eq(!Objects.equals(dto.getUseType(), null), TransCommonRegion::getUseType, dto.getUseType())
                        .eq(!Objects.equals(dto.getRegionId(), null), TransCommonRegion::getRegionId, dto.getRegionId())
                        .orderByDesc(TransCommonRegion::getCreatTime));
        List<TransCommonRegion> records = page.getRecords();

        //如果是常用问答，则增加答案返回
        if (CollectionUtils.isEmpty(records)){
            return ResponseWrap.<TransCommonAnswerListVO>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "查询成功");
        }
        List<TransCommonAnswerListVO> answer = getAnswer(records);
        Page<TransCommonAnswerListVO> transCommonAnswerListVOPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        transCommonAnswerListVOPage.setRecords(answer);
        return ResponseWrap.<TransCommonAnswerListVO>instance().coverToPage(transCommonAnswerListVOPage, "查询成功");
    }

    @Transactional
    @Override
    public ResponseWrap update(TransCommonSystemDTO dto) throws ValidFailedException {
        //查询语言名称
        TransLang transLang = transLangService.getById(dto.getFromId());
        if (null == transLang){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "语种不存在！");
        }
        dto.setFromName(transLang.getLangNameZh());

        TransCommonRegion system = this.getOne(Wrappers.<TransCommonRegion>lambdaQuery()
                .eq(TransCommonRegion::getRegionId, dto.getRegionId())
                .eq(TransCommonRegion::getFromId, dto.getFromId())
                .eq(TransCommonRegion::getTransContent, dto.getTransContent())
                .eq(TransCommonRegion::getUseType, dto.getUseType()));
        if (null != system){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "该语句已经存在！");
        }

        TransCommonRegion transCommonRegion = this.getById(dto.getId());

        //修改回答
        if (Objects.equals(dto.getUseType(),TransCommonUseType.QUESTION.getType())){

            if (null != transCommonRegion){
                transCommonAnswerService.update(Wrappers.<TransCommonAnswer>lambdaUpdate()
                        .eq(TransCommonAnswer::getQuestion, transCommonRegion.getTransContent())
                        .set(TransCommonAnswer::getQuestion, dto.getTransContent()));
            }
        }

        boolean b = this.update(Wrappers.<TransCommonRegion>lambdaUpdate()
                .set(!Objects.equals(dto.getFromId(), null), TransCommonRegion::getFromId, dto.getFromId())
                .set(!Objects.equals(dto.getUseType(), null), TransCommonRegion::getUseType, dto.getUseType())
                .set(StringUtils.isNotEmpty(dto.getTransContent()), TransCommonRegion::getTransContent, dto.getTransContent())
                .set(!Objects.equals(dto.getFromId(), null), TransCommonRegion::getFromName, dto.getFromName())
                .eq(TransCommonRegion::getId, dto.getId()));
        if (b){
            return ResponseWrap.instance().ok();
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败！");
    }

    @Override
    public ResponseWrap add(TransCommonSystemDTO dto) throws ValidFailedException {
        //查询语言名称
        TransLang transLang = transLangService.getById(dto.getFromId());
        if (null == transLang){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "语种不存在！");
        }
        dto.setFromName(transLang.getLangNameZh());

        //app传设备编号时去查找渠道ID和渠道名称
        if (StringUtils.isNotEmpty(dto.getDeviceTag())){
            Region region = getByDeviceTag(dto);
            dto.setRegionId(Long.valueOf(region.getId()));
            dto.setRegionName(region.getName());
        }

        //判断是否存在记录
        TransCommonRegion commonRegion = this.getOne(Wrappers.<TransCommonRegion>lambdaQuery()
                .eq(TransCommonRegion::getTransContent, dto.getTransContent())
                .eq(TransCommonRegion::getRegionId, dto.getRegionId())
                .eq(TransCommonRegion::getFromId, dto.getFromId())
                .eq(TransCommonRegion::getUseType, dto.getUseType()));
        if (null != commonRegion){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "该语句已经存在！");
        }
        //去除系统重复校验
//        TransCommonSystem system = transCommonSystemService.getOne(Wrappers.<TransCommonSystem>lambdaQuery()
//                .eq(TransCommonSystem::getTransContent, dto.getTransContent())
//                .eq(TransCommonSystem::getRegionId, dto.getRegionId())
//                .eq(TransCommonSystem::getFromId, dto.getFromId())
//                .eq(TransCommonSystem::getUseType, dto.getUseType()));
//        if (null != system){
//            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "该语句已经在系统默认中存在！");
//        }

        if (Objects.equals(dto.getRegionId(), null)){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道不存在！");
        }

        dto.setId(null);
        TransCommonRegion transCommon = JSONObject.parseObject(JSONObject.toJSONString(dto), TransCommonRegion.class);
        boolean save = this.save(transCommon);
        if (save){
            return ResponseWrap.instance().ok();
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败！");
    }

    @SneakyThrows
    Region getByDeviceTag(TransCommonSystemDTO dto){
        GetDeviceByTagDTO deviceDTO = new GetDeviceByTagDTO().builder().deviceTag(dto.getDeviceTag()).build();
        Device device = remoteDeviceApi.getDeviceByTag(deviceDTO).getData();
        if (null == device){
            throw new ValidFailedException("设备不存在");
        }
        GetRegionDTO regionDTO = new GetRegionDTO().builder().regionId(device.getRegionId()).build();
        Region region = remoteRegionApi.getRegion(regionDTO).getData();
        if (null == region){
            throw new ValidFailedException("渠道不存在");
        }
        return region;
    }

    @Transactional
    @Override
    public ResponseWrap del(TransCommonSystemDTO dto) throws ValidFailedException {
        TransCommonRegion transCommonRegion = this.getById(dto.getId());
        if (null == transCommonRegion){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "无对应记录！");
        }

        //同时删除回答
        if (Objects.equals(dto.getUseType(),TransCommonUseType.QUESTION.getType())){
            transCommonAnswerService.remove(Wrappers.<TransCommonAnswer>lambdaQuery()
                    .eq(StringUtils.isNotEmpty(transCommonRegion.getTransContent()), TransCommonAnswer::getQuestion, transCommonRegion.getTransContent()));
        }
        boolean b = this.removeById(dto.getId());
        if (b){
            return ResponseWrap.instance().ok();
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败！");
    }

}
