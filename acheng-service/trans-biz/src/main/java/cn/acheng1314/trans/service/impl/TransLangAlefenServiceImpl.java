package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AlefenLangPageDTO;
import cn.acheng1314.trans.dto.DelAlefenLangDTO;
import cn.acheng1314.trans.dto.TransLangAlefenDTO;
import cn.acheng1314.trans.dto.UpdateTransLangAlefenDTO;
import cn.acheng1314.trans.entity.TransLangAlefen;
import cn.acheng1314.trans.mapper.TransLangAlefenMapper;
import cn.acheng1314.trans.service.ITransLangAlefenService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * alefen语言mybatis实现类
 */
@Service
@Slf4j
public class TransLangAlefenServiceImpl extends ServiceImpl<TransLangAlefenMapper, TransLangAlefen> implements ITransLangAlefenService {

    @Override
    public ResponseWrap<Boolean> add(TransLangAlefenDTO dto) throws Exception {
        TransLangAlefen transLangAlefen = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangAlefen.class);
        Boolean addResult = this.save(transLangAlefen);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "alefen语言添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加alefen语言失败");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTransLangAlefenDTO dto) throws Exception {
        TransLangAlefen transLangAlefen = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangAlefen.class);
        Boolean updateResult = this.saveOrUpdate(transLangAlefen);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelAlefenLangDTO dto) throws Exception {
        //批量删除
        Boolean delResult = null;
        if (dto.getIds().size() > 1) {
            delResult = this.remove(Wrappers.<TransLangAlefen>lambdaUpdate().in(TransLangAlefen::getId, dto.getIds()));
        } else {
            //删除单个
            delResult = this.remove(Wrappers.<TransLangAlefen>lambdaUpdate().eq(TransLangAlefen::getId, dto.getIds().get(0)));
        }
        if (delResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    @Override
    public ResponseWrap<PageVo<TransLangAlefen>> getPageList(AlefenLangPageDTO dto) {
        Page<TransLangAlefen> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransLangAlefen> pageList = this.page(page);
        return ResponseWrap.<TransLangAlefen>instance().coverToPage(pageList, "alefen语言列表");
    }
}
