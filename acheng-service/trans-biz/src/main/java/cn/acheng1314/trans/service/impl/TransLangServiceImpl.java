package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.entity.TransLangDefault;
import cn.acheng1314.trans.service.ITransLangDefaultService;
import cn.acheng1314.trans.service.ITransLangService;
import cn.acheng1314.trans.dto.DelTransLangDTO;
import cn.acheng1314.trans.dto.LangPageDTO;
import cn.acheng1314.trans.dto.TransLangDTO;
import cn.acheng1314.trans.dto.UpdateTransLangDTO;
import cn.acheng1314.trans.entity.TransLang;
import cn.acheng1314.trans.mapper.TransLangMapper;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.StringUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
public class TransLangServiceImpl extends ServiceImpl<TransLangMapper, TransLang> implements ITransLangService {

    @Autowired
    private ITransLangDefaultService transLangDefaultService;

    @Override
    public Boolean add(TransLangDTO dto) {

        TransLang transLang = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLang.class);
        return this.save(transLang);
    }

    @Override
    public Boolean updateLang(UpdateTransLangDTO dto) throws Exception {
        TransLang transLang = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLang.class);
        return this.saveOrUpdate(transLang);
    }

    @Override
    public ResponseWrap<Boolean> delLang(DelTransLangDTO dto) throws Exception {

        List<TransLangDefault> list = transLangDefaultService.list(Wrappers.<TransLangDefault>lambdaUpdate()
                .in(TransLangDefault::getId, dto.getIds()));
        if (CollectionUtils.isNotEmpty(list)){
            List<String> collect = list.stream().filter(transLangDefault -> transLangDefault.getId() != null)
                    .map(TransLangDefault::getFromLangNameZh).collect(Collectors.toList());
            throw new ValidFailedException(collect.toString().replace("[","").replace("]","")+"语种存在默认配置");
        }

        Boolean removeTag = null;
        //删除语种，批量删除
        try {
            if (dto.getIds().size() > 1) {
                removeTag = this.remove(Wrappers.<TransLang>lambdaUpdate().in(TransLang::getId, dto.getIds()));
            } else {
                //单个删除
                removeTag = this.remove(Wrappers.<TransLang>lambdaUpdate().eq(TransLang::getId, dto.getIds().get(0)));
            }

            if (removeTag) {
                return ResponseWrap.<Boolean>instance().wrap(true, "删除语种成功！");
            }
        } catch (Exception e) {
            log.info("语种服务 -> 删除语种失败！", e);
        }

        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除语种失败！");

    }

    @Override
    public ResponseWrap<PageVo<TransLang>> getTransLangByPage(LangPageDTO dto) {

        //分页查询条件构造
        Page<TransLang> selectPage = new Page<>(dto.getPageNum(), dto.getPageSize());

        //分页查询
        IPage<TransLang> resultPage = this.page(selectPage, Wrappers.<TransLang>lambdaQuery()
                .like(StringUtils.isNotEmpty(dto.getLangNameZh()), TransLang::getLangNameZh, dto.getLangNameZh()));

        return ResponseWrap.<TransLang>instance().coverToPage(resultPage, "语言列表查询成功！");
    }


    @Override
    public ResponseWrap<List<TransLang>> findListByfromIds(List<Long> ids) {
        List<TransLang> result = new ArrayList<>();
        if (ids.size() > 1) {
            //批量查询
            result = list(Wrappers.<TransLang>lambdaQuery().in(TransLang::getId, ids).orderByDesc(TransLang::getId));
        } else {
            //单个查询
            TransLang region = getById(ids.get(0));
            result.add(region);
        }
        return ResponseWrap.<List<TransLang>>instance().wrap(result, "获取成功！");
    }



}
