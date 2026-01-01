package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.DelNoSupportDTO;
import cn.acheng1314.trans.dto.NoSupportPageDTO;
import cn.acheng1314.trans.dto.TransNoSupportDTO;
import cn.acheng1314.trans.dto.UpdateTransNoSupportDTO;
import cn.acheng1314.trans.entity.TransNoSupport;
import cn.acheng1314.trans.mapper.TransNoSupportMapper;
import cn.acheng1314.trans.service.ITransNoSupportService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 区域不技翻译列表mybatis服务
 */
@Service
@Slf4j
public class TransNoSupportServiceImpl extends ServiceImpl<TransNoSupportMapper, TransNoSupport> implements ITransNoSupportService {
    @Override
    public ResponseWrap<Boolean> add(TransNoSupportDTO dto) throws Exception {
        TransNoSupport transNoSupport = JSONObject.parseObject(JSONObject.toJSONString(dto), TransNoSupport.class);
        Boolean addResult = this.save(transNoSupport);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "区域不支持翻译添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加区域不支持翻译失败");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTransNoSupportDTO dto) throws Exception {
        TransNoSupport transNoSupport = JSONObject.parseObject(JSONObject.toJSONString(dto), TransNoSupport.class);
        Boolean updateResult = this.saveOrUpdate(transNoSupport);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelNoSupportDTO dto) throws Exception {
        //批量删除
        Boolean delResult = null;
        if (dto.getIds().size() > 1) {
            delResult = this.remove(Wrappers.<TransNoSupport>lambdaUpdate().in(TransNoSupport::getId, dto.getIds()));
        } else {
            //删除单个
            delResult = this.remove(Wrappers.<TransNoSupport>lambdaUpdate().eq(TransNoSupport::getId, dto.getIds().get(0)));
        }
        if (delResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    @Override
    public ResponseWrap<PageVo<TransNoSupport>> getPageList(NoSupportPageDTO dto) {
        Page<TransNoSupport> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransNoSupport> pageList = this.page(page);
        return ResponseWrap.<TransNoSupport>instance().coverToPage(pageList, "区域不支持翻译类型列表");
    }
}
