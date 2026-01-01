package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.mapper.TransLangDefaultMapper;
import cn.acheng1314.trans.service.ITransLangDefaultService;
import cn.acheng1314.trans.dto.DelTransLangDefaultDTO;
import cn.acheng1314.trans.dto.LangDefaultPageDTO;
import cn.acheng1314.trans.dto.TransLangDefaultDTO;
import cn.acheng1314.trans.dto.UpdateTransLangDefaultDTO;
import cn.acheng1314.trans.entity.TransLangDefault;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;

/**
 * 默认语言选择服务实现
 */
@Service
@Slf4j
public class TransLangDefaultServiceImpl extends ServiceImpl<TransLangDefaultMapper, TransLangDefault> implements ITransLangDefaultService {

    /**
     * 查区域默认语言
     *
     * @param fromId
     * @param toId
     * @param region
     * @return
     */
    @Override
    public ResponseWrap<TransLangDefault> getDefaultTransLang(Long fromId, Long toId, String region) {
        List<TransLangDefault> defaultList = list(Wrappers.<TransLangDefault>lambdaQuery()
                .eq(TransLangDefault::getFromLangId, fromId).eq(TransLangDefault::getToLangId, toId)
                .eq(TransLangDefault::getRegionCode, region)
                .orderByDesc(TransLangDefault::getId));
        if (defaultList == null || defaultList.isEmpty()) {
            return ResponseWrap.<TransLangDefault>instance().notFound("没有找到");
        }
        return ResponseWrap.<TransLangDefault>instance().wrap(defaultList.get(0), "成功");
    }

    /**
     * 添加区域语种默认平台
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Boolean> add(TransLangDefaultDTO dto) throws Exception {
        TransLangDefault langDefault = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangDefault.class);
        this.save(langDefault);
        return ResponseWrap.<Boolean>instance().wrap(true, "添加默认平台成功");
    }

    /**
     * 修改区域语种默认平台
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Boolean> update(UpdateTransLangDefaultDTO dto) throws Exception {
        TransLangDefault langDefault = JSONObject.parseObject(JSONObject.toJSONString(dto), TransLangDefault.class);
        this.saveOrUpdate(langDefault);
        return ResponseWrap.<Boolean>instance().wrap(true, "修改默认平台成功");
    }

    /**
     * 删除区域语种默认平台
     *
     * @param dto
     * @return
     * @throws Exception
     */
    @Override
    public ResponseWrap<Boolean> del(DelTransLangDefaultDTO dto) throws Exception {
        Boolean removeTag = null;
        //删除，批量删除
        try {
            if (dto.getIds().size() > 1) {
                //批量删除redis缓存的权重
                Collection<TransLangDefault> defaults = this.listByIds(dto.getIds());
                removeTag = this.removeByIds(dto.getIds());
            } else {
                TransLangDefault langDefault = this.getById(dto.getIds().get(0));
                if (null == langDefault) {
                    return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.NOT_FOUND, "删除失败，未找到该平台！");
                }
                //单个删除
                removeTag = this.removeById(langDefault.getId());
            }
            if (removeTag) {
                return ResponseWrap.<Boolean>instance().wrap(true, "删除默认平台成功！");
            }
        } catch (Exception e) {
            log.info("语种默认平台服务 -> 删除失败！", e);
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除默认平台失败！");
    }

    @Override
    public ResponseWrap<PageVo<TransLangDefault>> getPageList(LangDefaultPageDTO dto) {
        //分页查询条件构造
        Page<TransLangDefault> selectPage = new Page<>(dto.getPageNum(), dto.getPageSize());

        //分页查询
        IPage<TransLangDefault> resultPage = this.page(selectPage);

        return ResponseWrap.<TransLangDefault>instance().coverToPage(resultPage, "源语言到目标语言默认平台列表查询成功！");
    }
}
