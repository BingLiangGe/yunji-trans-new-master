package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelMicrosoftLangDTO;
import cn.acheng1314.trans.dto.MicrosoftLangPageDTO;
import cn.acheng1314.trans.dto.TransLangMicrosoftDTO;
import cn.acheng1314.trans.dto.UpdateTransLangMicrosoftDTO;
import cn.acheng1314.trans.entity.TransLangMicrosoft;
import cn.acheng1314.trans.mapper.TransLangMicrosoftMapper;
import cn.acheng1314.trans.service.ITransLangMicrosoftService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 微软语言mybatis服务实现
 */
@Service
@Slf4j
public class TransLangMicrosoftServiceImpl extends ServiceImpl<TransLangMicrosoftMapper, TransLangMicrosoft> implements ITransLangMicrosoftService {
    @Override
    public ResponseWrap<Boolean> add(TransLangMicrosoftDTO dto) throws Exception {
        TransLangMicrosoft transLangMicrosoft = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangMicrosoft.class);
        Boolean addResult = this.save(transLangMicrosoft);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "微软语言添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加微软语言失败");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTransLangMicrosoftDTO dto) throws Exception {
        TransLangMicrosoft transLangMicrosoft = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangMicrosoft.class);
        Boolean updateResult = this.saveOrUpdate(transLangMicrosoft);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelMicrosoftLangDTO dto) throws Exception {
        //批量删除
        Boolean delResult = null;
        if (dto.getIds().size() > 1) {
            delResult = this.remove(Wrappers.<TransLangMicrosoft>lambdaUpdate().in(TransLangMicrosoft::getId, dto.getIds()));
        } else {
            //删除单个
            delResult = this.remove(Wrappers.<TransLangMicrosoft>lambdaUpdate().eq(TransLangMicrosoft::getId, dto.getIds().get(0)));
        }
        if (delResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    @Override
    public ResponseWrap<PageVo<TransLangMicrosoft>> getPageList(MicrosoftLangPageDTO dto) {
        Page<TransLangMicrosoft> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransLangMicrosoft> pageList = this.page(page);
        return ResponseWrap.<TransLangMicrosoft>instance().coverToPage(pageList, "微软语言列表");
    }
}
