package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.service.ITransLangNiuService;
import cn.acheng1314.trans.dto.DelNiuLangDTO;
import cn.acheng1314.trans.dto.NiuLangPageDTO;
import cn.acheng1314.trans.dto.TransLangNiuDTO;
import cn.acheng1314.trans.dto.UpdateTransLangNiuDTO;
import cn.acheng1314.trans.entity.TransLangNiu;
import cn.acheng1314.trans.mapper.TransLangNiuMapper;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 小牛语言mybatis服务实现
 */
@Service
@Slf4j
public class TransLangNiuServiceImpl extends ServiceImpl<TransLangNiuMapper, TransLangNiu> implements ITransLangNiuService {
    /**
     * 添加
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Boolean> add(TransLangNiuDTO dto) throws Exception {
        TransLangNiu transLangNiu = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangNiu.class);
        Boolean addResult = this.save(transLangNiu);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "小牛语言添加成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加小牛语言失败");
    }

    /**
     * 修改
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Boolean> update(UpdateTransLangNiuDTO dto) throws Exception {
        TransLangNiu transLangNiu = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangNiu.class);
        Boolean updateResult = this.saveOrUpdate(transLangNiu);
        if (updateResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    /**
     * 删除
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Boolean> del(DelNiuLangDTO dto) throws Exception {
        //批量删除
        Boolean delResult = null;
        if (dto.getIds().size() > 1) {
            delResult = this.remove(Wrappers.<TransLangNiu>lambdaUpdate().in(TransLangNiu::getId, dto.getIds()));
        } else {
            //删除单个
            delResult = this.remove(Wrappers.<TransLangNiu>lambdaUpdate().eq(TransLangNiu::getId, dto.getIds().get(0)));
        }
        if (delResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "删除成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败");
    }

    /**
     * 查询列表
     *
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<PageVo<TransLangNiu>> getPageList(NiuLangPageDTO dto) {
        Page<TransLangNiu> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        IPage<TransLangNiu> pageList = this.page(page);
        return ResponseWrap.<TransLangNiu>instance().coverToPage(pageList, "小牛语言列表");
    }
}
