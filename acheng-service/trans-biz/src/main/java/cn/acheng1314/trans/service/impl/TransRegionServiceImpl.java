package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.service.ITransRegionService;
import cn.acheng1314.trans.dto.DelTransRegionDTO;
import cn.acheng1314.trans.dto.TransRegionDTO;
import cn.acheng1314.trans.dto.TransRegionPageDTO;
import cn.acheng1314.trans.dto.UpdateTransRegionDTO;
import cn.acheng1314.trans.entity.TransRegion;
import cn.acheng1314.trans.mapper.TransRegionMapper;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * 区域
 */
@Service
@Slf4j
public class TransRegionServiceImpl extends ServiceImpl<TransRegionMapper, TransRegion> implements ITransRegionService {
    @Override
    public ResponseWrap<Boolean> add(TransRegionDTO dto) throws Exception {
        TransRegion transRegion = JSONObject.parseObject(JSONObject.toJSONString(dto), TransRegion.class);
        Boolean addResult = this.save(transRegion);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "添加区域成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加区域失败");
    }

    @Override
    public ResponseWrap<Boolean> del(DelTransRegionDTO dto) throws Exception {
        Boolean removeTag = null;
        //删除，批量删除
        try {
            if (dto.getIds().size() > 1) {
                removeTag = this.remove(Wrappers.<TransRegion>lambdaUpdate().in(TransRegion::getId, dto.getIds()));
            } else {
                //单个删除
                removeTag = this.remove(Wrappers.<TransRegion>lambdaUpdate().eq(TransRegion::getId, dto.getIds().get(0)));
            }

            if (removeTag) {
                return ResponseWrap.<Boolean>instance().wrap(true, "删除成功！");
            }
        } catch (Exception e) {
            log.info("区域服务 -> 删除失败！", e);
        }

        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败！");
    }

    @Override
    public ResponseWrap<Boolean> update(UpdateTransRegionDTO dto) throws Exception {
        TransRegion transRegion = JSONObject.parseObject(JSONObject.toJSONString(dto), TransRegion.class);

        boolean addResult = this.saveOrUpdate(transRegion);
        if (addResult) {
            return ResponseWrap.<Boolean>instance().wrap(true, "修改成功");
        }
        return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "修改失败");
    }

    @Override
    public ResponseWrap<PageVo<TransRegion>> getPageList(TransRegionPageDTO dto) {
        //分页查询条件构造
        Page<TransRegion> selectPage = new Page<>(dto.getPageNum(), dto.getPageSize());

        //分页查询
        IPage<TransRegion> resultPage = this.page(selectPage);

        return ResponseWrap.<TransRegion>instance().coverToPage(resultPage, "区域列表查询成功！");
    }
}
