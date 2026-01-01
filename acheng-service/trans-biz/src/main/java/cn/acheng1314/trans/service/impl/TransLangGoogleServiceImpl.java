package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelGoogleLangDTO;
import cn.acheng1314.trans.dto.GoogleLangPageDTO;
import cn.acheng1314.trans.dto.TransLangGoogleDTO;
import cn.acheng1314.trans.dto.UpdateTransLangGoogleDTO;
import cn.acheng1314.trans.entity.TransLangGoogle;
import cn.acheng1314.trans.mapper.TransLangGoogleMapper;
import cn.acheng1314.trans.service.ITransLangGoogleService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * google语言mybatis服务实现
 */
@Service
@Slf4j
public class TransLangGoogleServiceImpl extends ServiceImpl<TransLangGoogleMapper, TransLangGoogle> implements ITransLangGoogleService {
    @Override
    public ResponseWrap<Boolean> add(TransLangGoogleDTO dto) throws Exception {
        TransLangGoogle transLangGoogle = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangGoogle.class);
        Boolean addResult = this.save(transLangGoogle);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "google语言添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "google语言添加失败");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTransLangGoogleDTO dto) throws Exception {
        TransLangGoogle transLangGoogle = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangGoogle.class);
        Boolean updateResult = this.saveOrUpdate(transLangGoogle);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelGoogleLangDTO dto) throws Exception {
        Boolean moveFlag = null;
        if (dto.getIds().size() > 1) {
            moveFlag = this.remove(Wrappers.<TransLangGoogle>lambdaUpdate().in(TransLangGoogle::getId, dto.getIds()));
        } else {
            moveFlag = this.remove(Wrappers.<TransLangGoogle>lambdaUpdate().eq(TransLangGoogle::getId, dto.getIds().get(0)));
        }
        if (moveFlag) {
            return ResponseWrap.<Boolean>instance().wrap(true, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    @Override
    public ResponseWrap<PageVo<TransLangGoogle>> getPageList(GoogleLangPageDTO dto) {
        Page<TransLangGoogle> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransLangGoogle> pageList = this.page(page);
        return ResponseWrap.<TransLangGoogle>instance().coverToPage(pageList, "google语言列表");
    }
}
