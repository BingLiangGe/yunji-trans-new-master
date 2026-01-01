package cn.acheng1314.user.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.user.dto.RegionMobileDisableDTO;
import cn.acheng1314.user.dto.RegionMobileSaveDTO;
import cn.acheng1314.user.dto.RegionMobileUpdateDTO;
import cn.acheng1314.user.entity.RegionMobile;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Objects;

@FeignClient(contextId = "remoteRegionMobileApi", value = "acheng-user")
public interface RemoteRegionMobileApi {

    @PostMapping("/region/mobile/save")
    ResponseWrap<Void> save(@Validated @RequestBody RegionMobileSaveDTO dto);

    /**
     * 更新
     * @param dto
     * @return
     */
    @PostMapping("/region/mobile/update")
    ResponseWrap<Void> update(@Validated @RequestBody RegionMobileUpdateDTO dto);

    /**
     * 根据id获取详细
     * @param id
     * @return
     */
    @GetMapping("/region/mobile/getById/{id}")
    ResponseWrap<RegionMobile> getById(@PathVariable Integer id);


    /**
     * 禁用/解禁
     * @param dto
     * @return
     */
    @PostMapping("/region/mobile/disableMobile")
    ResponseWrap<Void> disableMobile(@Validated @RequestBody RegionMobileDisableDTO dto);

    /**
     * 删除
     * @param id
     * @return
     */
    @GetMapping("/region/mobile/del/{id}")
    ResponseWrap<Void> del(@PathVariable Integer id);

    /**
     * 根据手机号获取渠道
     * @param mobile
     * @return
     */
    @GetMapping("/region/mobile/getByMobile/{mobile}")
    ResponseWrap<RegionMobile> getByMobile(@PathVariable String mobile);
}
