package cn.acheng1314.user.controller;

import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.okhttp.HttpMethod;
import acheng1314.cn.util.okhttp.OkUtil;
import cn.acheng1314.region.entity.Region;
import cn.acheng1314.region.feign.RemoteRegionApi;
import cn.acheng1314.user.dto.RegionMobileDisableDTO;
import cn.acheng1314.user.dto.RegionMobileSaveDTO;
import cn.acheng1314.user.dto.RegionMobileUpdateDTO;
import cn.acheng1314.user.entity.RegionMobile;
import cn.acheng1314.user.service.IRegionMobileService;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;

/**
 * 渠道绑定外部手机号
 */
@Slf4j
@RestController
@RequestMapping("/region/mobile")
public class RegionMobileController {

    @Autowired
    private IRegionMobileService regionMobileService;

    @Autowired
    private RemoteRegionApi remoteRegionApi;

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    private final Lock lock = new ReentrantLock();

    @Value("${meeting.url}")
    private String meeting_url;

    /**
     * 获取授权token
     *
     * @return
     */
    private String getAuth() {
        try {
            lock.lock();
            return Optional.ofNullable(redisTemplate.opsForValue().get("meeting_token"))
                    .orElseGet(() -> {
                        String json = OkUtil.instance(String.format("%s%s%s", meeting_url, "/acheng-auth/authentication/getToken/", "e4d9c1330e5527d0121eff57fb0d3a13"))
                                .method(HttpMethod.GET)
                                .execute();
                        JSONObject jsonObject = JSON.parseObject(json);
                        JSONObject data = jsonObject.getJSONObject("data");
                        String t = data.getString("token");
                        redisTemplate.opsForValue().set("meeting_token", t, 24 * 60 * 60 * 1000, TimeUnit.MILLISECONDS);
                        return t;
                    });
        } finally {
            lock.unlock();
        }

    }

    /**
     * 检查手机号是否在会议系统注册过
     *
     * @return
     */
    private Boolean mobileHasOk(String mobile) {
        try {
            String json = OkUtil.instance(String.format("%s%s%s", meeting_url, "/acheng-user/user/checkMobile/", mobile))
                    .method(HttpMethod.GET)
                    .header("token", getAuth())
                    .execute();
            JSONObject jsonObject = JSON.parseObject(json);
            if (HttpStatus.OK.value() != jsonObject.getInteger("code")) {
                log.info("调用会议系统核实手机号接口出错，mobile:{}，错误信息:{}", mobile, jsonObject.getString("msg"));
                return false;
            }
            return jsonObject.getBoolean("data");
        } catch (Exception e) {
            log.info("调用会议系统核实手机号接口异常:", e);
        }
        return false;
    }


    /**
     * 保存信息
     *
     * @param dto
     * @return
     */
    @PostMapping("/save")
    public ResponseWrap<Void> save(@Validated @RequestBody RegionMobileSaveDTO dto) {
        Region region = remoteRegionApi.getByRegionCode(dto.getRegionCode()).getData();
        if (region == null) return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.NOT_FOUND, "找不到渠道信息！");
        RegionMobile regionMobile = regionMobileService.getOne(Wrappers.<RegionMobile>lambdaQuery().eq(RegionMobile::getMobile, dto.getMobile()));
        if (regionMobile != null) return ResponseWrap.<Void>instance().ok();
        if (!mobileHasOk(dto.getMobile())) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.NOT_FOUND, "手机号不存在！");
        }
        regionMobile = new RegionMobile();
        regionMobile.setMobile(dto.getMobile());
        regionMobile.setRegionId(region.getId());
        regionMobileService.save(regionMobile);
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 更新
     *
     * @param dto
     * @return
     */
    @PostMapping("/update")
    public ResponseWrap<Void> update(@Validated @RequestBody RegionMobileUpdateDTO dto) {
        regionMobileService.update(Wrappers.<RegionMobile>lambdaUpdate()
                .set(StringUtils.isNotBlank(dto.getMobile()), RegionMobile::getMobile, dto.getMobile())
                .set(!Objects.equals(dto.getRegionId(), null), RegionMobile::getRegionId, dto.getRegionId())
                .eq(RegionMobile::getId, dto.getId()));
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 根据id获取详细
     *
     * @param id
     * @return
     */
    @GetMapping("/getById/{id}")
    public ResponseWrap<RegionMobile> getById(@PathVariable Integer id) {
        return ResponseWrap.<RegionMobile>instance().ok(regionMobileService.getById(id));
    }

    /**
     * 根据id获取详细
     *
     * @param mobile
     * @return
     */
    @GetMapping("/getByMobile/{mobile}")
    public ResponseWrap<RegionMobile> getByMobile(@PathVariable String mobile) {
        return ResponseWrap.<RegionMobile>instance().ok(regionMobileService.getOne(Wrappers.<RegionMobile>lambdaQuery().eq(RegionMobile::getMobile, mobile)));
    }


    /**
     * 禁用/解禁
     *
     * @param dto
     * @return
     */
    @PostMapping("/disableMobile")
    public ResponseWrap<Void> disableMobile(@Validated @RequestBody RegionMobileDisableDTO dto) {
        regionMobileService.update(Wrappers.<RegionMobile>lambdaUpdate()
                .set(RegionMobile::getDisableStatus, dto.getDisableStatus())
                .eq(RegionMobile::getId, dto.getId()));
        return ResponseWrap.<Void>instance().ok();
    }

    /**
     * 删除
     *
     * @param id
     * @return
     */
    @GetMapping("/del/{id}")
    public ResponseWrap<Void> del(@PathVariable Integer id) {
        regionMobileService.removeById(id);
        return ResponseWrap.<Void>instance().ok();
    }
}
