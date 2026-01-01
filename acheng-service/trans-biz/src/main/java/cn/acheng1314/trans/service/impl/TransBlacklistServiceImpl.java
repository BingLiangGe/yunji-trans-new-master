package cn.acheng1314.trans.service.impl;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AddTransBlacklist;
import cn.acheng1314.trans.dto.DelTransBlacklistDTO;
import cn.acheng1314.trans.dto.TransBlacklistPageDTO;
import cn.acheng1314.trans.dto.UpdateTransBlacklist;
import cn.acheng1314.trans.entity.TransBlacklist;
import cn.acheng1314.trans.mapper.TransBlacklistMapper;
import cn.acheng1314.trans.service.ITransBlacklistService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

/**
 * @author fangjiawen
 * @date 2020/4/13 18:43
 * @Description: 黑名单
 */
@Service("transBlacklistService")
@Slf4j
public class TransBlacklistServiceImpl extends ServiceImpl<TransBlacklistMapper,TransBlacklist> implements ITransBlacklistService {
    @Autowired
    private TransBlacklistMapper transBlacklistMapper;

    @Override
    public TransBlacklist getBlacklistByIpAndLock(String ip, boolean isLock) {
        return transBlacklistMapper.selectOne(Wrappers.<TransBlacklist>lambdaQuery()
                .eq(TransBlacklist::getIp, ip)
                .eq(TransBlacklist::getIsLock, isLock));
    }

    @Override
    public TransBlacklist getBlacklistByIp(String ip) {
        return transBlacklistMapper.selectOne(Wrappers.<TransBlacklist>lambdaQuery()
                .eq(TransBlacklist::getIp, ip));
    }

    /**
     * 添加黑名单
     * @param dto
     * @return
     */
    @Override
    public ResponseWrap<TransBlacklist> addBlacklist(AddTransBlacklist dto) {
        TransBlacklist transBlacklist = new TransBlacklist();
        transBlacklist.setIp(dto.getIp());
        transBlacklist.setIsLock(true);
        transBlacklistMapper.insert(transBlacklist);
        return ResponseWrap.<TransBlacklist>instance().wrap(transBlacklist, "添加成功！");
    }

    @Override
    public ResponseWrap<Boolean> delByIds(DelTransBlacklistDTO dto) {
        Boolean removeTag = null;
        //删除，批量删除
        try {
            if (dto.getBlacklistIds().size() > 1) {
                removeTag = this.remove(Wrappers.<TransBlacklist>lambdaUpdate().in(TransBlacklist::getId, dto.getBlacklistIds()));
            } else {
                //单个删除
                removeTag = this.remove(Wrappers.<TransBlacklist>lambdaUpdate().eq(TransBlacklist::getId, dto.getBlacklistIds().get(0)));
            }

            if (removeTag) {
                return ResponseWrap.<Boolean>instance().wrap(true, "删除黑名单成功！");
            }
        } catch (Exception e) {
            log.info("翻译服务 -> 删除黑名单失败！", e);
            return ResponseWrap.<Boolean>instance().initHttpCode(HttpStatus.BAD_REQUEST, "配置黑名单失败！");
        }

        return ResponseWrap.<Boolean>instance().ok();
    }

    /**
     * 根据id和结算标识更新数据
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap<TransBlacklist> updateByIdAndIsLock(UpdateTransBlacklist dto) {
        TransBlacklist transBlacklist = transBlacklistMapper.selectById(dto.getId());
        if(null == transBlacklist) {
            throw new NotFoundException("数据不存在");
        }
        transBlacklist.setIsLock(dto.getIsLock());
        transBlacklistMapper.updateById(transBlacklist);
        return ResponseWrap.<TransBlacklist>instance().wrap(transBlacklist, "更新成功！");
    }

    /**
     * 分页查询黑名单列表
     * @param dto
     * @return
     */
    @SneakyThrows
    @Override
    public ResponseWrap<PageVo<TransBlacklist>> findPage(TransBlacklistPageDTO dto) {
        IPage<TransBlacklist> page = page(new Page<>(dto.getPageNum(), dto.getPageSize()),
                Wrappers.<TransBlacklist>lambdaQuery()
                        .eq(StringUtils.isNotBlank(dto.getIp()), TransBlacklist::getIp, dto.getIp())
                        .eq(null != dto.getIsLock(), TransBlacklist::getIsLock, dto.getIsLock())
                        .orderByDesc(TransBlacklist::getUpdateTime)
        );
        return ResponseWrap.<TransBlacklist>instance().coverToPage(page, "分页查询黑名单列表成功！");
    }
}
