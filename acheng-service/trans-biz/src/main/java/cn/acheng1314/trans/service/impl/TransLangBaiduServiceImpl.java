package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.service.ITransLangBaiduService;
import cn.acheng1314.trans.dto.BaiduLangPageDTO;
import cn.acheng1314.trans.dto.DelBaiduLangDTO;
import cn.acheng1314.trans.dto.TransLangBaiduDTO;
import cn.acheng1314.trans.dto.UpdateTransLangBaiduDTO;
import cn.acheng1314.trans.entity.TransLangBaidu;
import cn.acheng1314.trans.mapper.TransLangBaiduMapper;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 百度语言mybatis服务实现类
 */
@Service
@Slf4j
public class TransLangBaiduServiceImpl extends ServiceImpl<TransLangBaiduMapper, TransLangBaidu> implements ITransLangBaiduService {
    @Override
    public ResponseWrap<Boolean> add(TransLangBaiduDTO dto) throws Exception {
        TransLangBaidu transLangBaidu = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangBaidu.class);
        Boolean addResult = this.save(transLangBaidu);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "百度语言添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "百度语言添加失败");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTransLangBaiduDTO dto) throws Exception {
        TransLangBaidu transLangBaidu = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangBaidu.class);
        Boolean updateResult = this.saveOrUpdate(transLangBaidu);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelBaiduLangDTO dto) throws Exception {
        Boolean moveFlag = null;
        if (dto.getIds().size() > 1) {
            moveFlag = this.remove(Wrappers.<TransLangBaidu>lambdaUpdate().in(TransLangBaidu::getId, dto.getIds()));
        } else {
            moveFlag = this.remove(Wrappers.<TransLangBaidu>lambdaUpdate().eq(TransLangBaidu::getId, dto.getIds().get(0)));
        }
        if (moveFlag) {
            return ResponseWrap.<Boolean>instance().wrap(true, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    @Override
    public ResponseWrap<PageVo<TransLangBaidu>> getPageList(BaiduLangPageDTO dto) {
        Page<TransLangBaidu> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransLangBaidu> pageList = this.page(page);
        return ResponseWrap.<TransLangBaidu>instance().coverToPage(pageList, "百度语言列表");
    }
}
