package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.trans.dto.TransCommonSystemDTO;
import cn.acheng1314.trans.entity.*;
import cn.acheng1314.trans.enums.TransCommonUseType;
import cn.acheng1314.trans.mapper.TransCommonSystemMapper;
import cn.acheng1314.trans.service.*;
import cn.acheng1314.trans.vo.TransCommonAnswerListVO;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
public class TransCommonSystemServiceImpl extends ServiceImpl<TransCommonSystemMapper, TransCommonSystem> implements ITransCommonSystemService {

    @Autowired
    private TransCommonRegionServiceImpl transCommonRegionService;

    @Autowired
    private ITransLangService transLangService;

    @Autowired
    private ITransCommonAnswerService transCommonAnswerService;

    @Override
    public ResponseWrap page(TransCommonSystemDTO dto) {
        IPage<TransCommonSystem> page = this.page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransCommonSystem>lambdaQuery()
                        .eq(!Objects.equals(dto.getFromId(), null), TransCommonSystem::getFromId, dto.getFromId())
                        .eq(!Objects.equals(dto.getUseType(), null), TransCommonSystem::getUseType, dto.getUseType())
                        .eq(StringUtils.isNotBlank(dto.getTransContent()), TransCommonSystem::getTransContent, dto.getTransContent())
                        .eq(!Objects.equals(dto.getRegionId(), null), TransCommonSystem::getRegionId, dto.getRegionId())
                        .orderByDesc(TransCommonSystem::getCreatTime));
        List<TransCommonSystem> records = page.getRecords();

        //如果是常用问答，则增加答案返回
        if (CollectionUtils.isEmpty(records)){
            return ResponseWrap.<TransCommonAnswerListVO>instance().coverToPage(new Page<>(dto.getPageNum(), dto.getPageSize()), "查询成功");
        }
        List<TransCommonAnswerListVO> answer = getAnswer(records);
        Page<TransCommonAnswerListVO> transCommonAnswerListVOPage = new Page<>(page.getCurrent(), page.getSize(), page.getTotal());
        transCommonAnswerListVOPage.setRecords(answer);
        return ResponseWrap.<TransCommonAnswerListVO>instance().coverToPage(transCommonAnswerListVOPage, "查询成功");
    }

    /**
     *获取常用问答回答
     */
    private List<TransCommonAnswerListVO> getAnswer(List<TransCommonSystem> list){
        return list.stream().map(transCommonSystem -> {
            TransCommonAnswerListVO transCommonAnswerListVO = JSONObject.parseObject(JSONObject.toJSONString(transCommonSystem), TransCommonAnswerListVO.class);
            transCommonAnswerListVO.setAnswer(transCommonAnswerService.list(Wrappers.<TransCommonAnswer>lambdaQuery()
                    .eq(TransCommonAnswer::getQuestion, transCommonAnswerListVO.getTransContent())));
            return transCommonAnswerListVO;
        }).collect(Collectors.toList());
    }

    @SneakyThrows
    @Override
    public ResponseWrap add(TransCommonSystemDTO dto) {
        //查询语言名称
        TransLang transLang = transLangService.getById(dto.getFromId());
        if (null == transLang){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "语种不存在！");
        }
        dto.setFromName(transLang.getLangNameZh());

        //app传设备编号时去查找渠道ID和渠道名称
        if (StringUtils.isNotEmpty(dto.getDeviceTag())){
            Region region = transCommonRegionService.getByDeviceTag(dto);
            dto.setRegionId(Long.valueOf(region.getId()));
            dto.setRegionName(region.getName());
        }

        TransCommonSystem system = this.getOne(Wrappers.<TransCommonSystem>lambdaQuery()
                .eq(TransCommonSystem::getTransContent, dto.getTransContent())
                .eq(TransCommonSystem::getUseType, dto.getUseType())
                .eq(TransCommonSystem::getFromId, dto.getFromId())
                .eq(TransCommonSystem::getRegionId, dto.getRegionId()));
        if (null != system){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "该语句已经存在！");
        }

        if (Objects.equals(dto.getRegionId(), null)){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "渠道不存在！");
        }

        TransCommonSystem transCommonSystem = JSONObject.parseObject(JSON.toJSONString(dto), TransCommonSystem.class);
        boolean save = this.save(transCommonSystem);
        if (save){
            return ResponseWrap.instance().ok();
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap edit(TransCommonSystemDTO dto) {
        TransCommonSystem system = this.getOne(Wrappers.<TransCommonSystem>lambdaQuery()
                .eq(TransCommonSystem::getTransContent, dto.getTransContent())
                .eq(TransCommonSystem::getRegionId, dto.getRegionId())
                .eq(TransCommonSystem::getFromId, dto.getFromId())
                .eq(TransCommonSystem::getUseType, dto.getUseType()));
        if (null != system){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "该语句已经存在！");
        }

        //查询语言名称
        TransLang transLang = transLangService.getById(dto.getFromId());
        if (null == transLang){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "语种不存在！");
        }
        dto.setFromName(transLang.getLangNameZh());
        TransCommonSystem transCommonSystem = JSONObject.parseObject(JSON.toJSONString(dto), TransCommonSystem.class);
        //同时修改回答
        TransCommonSystem oldTransCommonSystem = this.getById(dto.getId());

        if (null == oldTransCommonSystem){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "语言不存在！");
        }
        if (Objects.equals(dto.getUseType(),TransCommonUseType.QUESTION.getType())){
                transCommonAnswerService.update(Wrappers.<TransCommonAnswer>lambdaUpdate()
                        .eq(TransCommonAnswer::getQuestion, oldTransCommonSystem.getTransContent())
                        .set(TransCommonAnswer::getQuestion, dto.getTransContent()));
        }

        boolean update = this.update(transCommonSystem, Wrappers.<TransCommonSystem>lambdaUpdate().eq(TransCommonSystem::getId, dto.getId()));
        if (update){
            return ResponseWrap.instance().ok();
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败！");
    }

    @SneakyThrows
    @Override
    public ResponseWrap delete(TransCommonSystemDTO dto) {
        TransCommonSystem transCommonSystem = this.getById(dto.getId());
        if (null == transCommonSystem){
            return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "无对应记录！");
        }

        //同时删除回答
        if (Objects.equals(dto.getUseType(),TransCommonUseType.QUESTION.getType())){
            transCommonAnswerService.remove(Wrappers.<TransCommonAnswer>lambdaQuery()
                    .eq(StringUtils.isNotEmpty(transCommonSystem.getTransContent()), TransCommonAnswer::getQuestion, transCommonSystem.getTransContent()));
        }
        boolean remove = this.remove(Wrappers.<TransCommonSystem>lambdaQuery().eq(TransCommonSystem::getId, dto.getId()));
        if (remove){
            return ResponseWrap.instance().ok();
        }
        return ResponseWrap.instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败！");
    }

}
