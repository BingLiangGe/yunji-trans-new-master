package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.service.ITransLangYoudaoService;
import cn.acheng1314.trans.dto.DelYoudaoLangDTO;
import cn.acheng1314.trans.dto.TransLangYoudaoDTO;
import cn.acheng1314.trans.dto.UpdateTransLangYoudaoDTO;
import cn.acheng1314.trans.dto.YoudaoLangPageDTO;
import cn.acheng1314.trans.entity.TransLangYoudao;
import cn.acheng1314.trans.mapper.TransLangYoudaoMapper;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 有道语言mybatis服务实现
 */
@Service
@Slf4j
public class TransLangYoudaoServiceImpl extends ServiceImpl<TransLangYoudaoMapper, TransLangYoudao> implements ITransLangYoudaoService {
    @Override
    public ResponseWrap<Boolean> add(TransLangYoudaoDTO dto) throws Exception {
        TransLangYoudao transLangYoudao = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangYoudao.class);
        Boolean addResult = this.save(transLangYoudao);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "有道语言添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加有道语言失败");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTransLangYoudaoDTO dto) throws Exception {
        TransLangYoudao transLangYoudao = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangYoudao.class);
        Boolean updateResult = this.saveOrUpdate(transLangYoudao);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelYoudaoLangDTO dto) throws Exception {
        //批量删除
        Boolean delResult = null;
        if (dto.getIds().size() > 1) {
            delResult = this.remove(Wrappers.<TransLangYoudao>lambdaUpdate().in(TransLangYoudao::getId, dto.getIds()));
        } else {
            //删除单个
            delResult = this.remove(Wrappers.<TransLangYoudao>lambdaUpdate().eq(TransLangYoudao::getId, dto.getIds().get(0)));
        }
        if (delResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    @Override
    public ResponseWrap<PageVo<TransLangYoudao>> getPageList(YoudaoLangPageDTO dto) {
        Page<TransLangYoudao> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransLangYoudao> pageList = this.page(page);
        return ResponseWrap.<TransLangYoudao>instance().coverToPage(pageList, "有道语言列表");
    }
}
