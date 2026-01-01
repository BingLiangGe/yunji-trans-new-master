package cn.acheng1314.trans.feign;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.AddTransBlacklist;
import cn.acheng1314.trans.dto.DelTransBlacklistDTO;
import cn.acheng1314.trans.dto.TransBlacklistPageDTO;
import cn.acheng1314.trans.dto.UpdateTransBlacklist;
import cn.acheng1314.trans.entity.TransBlacklist;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * 翻译服务
 */
@FeignClient(contextId = "remoteTransBlacklistApi", value = "acheng-trans")
public interface RemoteTransBlacklistApi {

    /**
     * 添加黑名单
     */
    @PostMapping("/blacklist/add")
    @ResponseBody
    ResponseWrap<TransBlacklist> add(@Validated @RequestBody AddTransBlacklist dto);

    /**
     * 删除黑名单
     *
     * @param dto
     * @return
     */
    @PostMapping("/blacklist/del")
    @ResponseBody
    ResponseWrap<Boolean> del(@Validated @RequestBody DelTransBlacklistDTO dto);

    /**
     * 更新黑名单
     *
     * @param dto
     * @return
     */
    @PostMapping("/blacklist/update")
    @ResponseBody
    ResponseWrap<Boolean> update(@Validated @RequestBody UpdateTransBlacklist dto);

    /**
     * 分页查询黑名单信息
     * @param dto
     * @return
     */
    @PostMapping("/blacklist/page")
    @ResponseBody
    ResponseWrap<PageVo<TransBlacklist>> page(@Validated @RequestBody TransBlacklistPageDTO dto);

}
