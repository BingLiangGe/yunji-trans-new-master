package cn.acheng1314.app.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.app.vo.AppShareVO;
import cn.acheng1314.device.dto.AppShareDTO;
import cn.acheng1314.device.feign.RemoteDeviceCloudFileApi;
import cn.acheng1314.device.vo.DeviceCloudFileVO;
import cn.acheng1314.operator.entity.AppShare;
import cn.acheng1314.operator.feign.RemoteAppShareApi;
import cn.acheng1314.pay.utils.StringUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.IOUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.PrintWriter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/app/share")
public class AppShareController {

    @Autowired
    private RemoteAppShareApi remoteAppShareApi;

    @Autowired
    private RemoteDeviceCloudFileApi remoteDeviceCloudFileApi;

    /**
     * 生成分享连接
     * @param dto
     * @param userPrincipal
     * @return
     */
    @PostMapping("/createShare")
    public ResponseWrap<AppShare> createShare(@RequestBody AppShareDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserId(userPrincipal.getUserId());
        return remoteAppShareApi.createShare(dto);
    }

    /**
     * 获取数据
     * @param appShareVO
     * @return
     */
    @PostMapping("/getDate")
    ResponseWrap<List<DeviceCloudFileVO>> getDate(@RequestBody AppShareVO appShareVO) {
        return remoteAppShareApi.getDate(appShareVO.getShareId());
    }

    /**
     * 下载文件
     * @param response
     * @param dto
     */
    @PostMapping("/downloadText")
    public void downloadText(HttpServletResponse response, @RequestBody AppShareDTO dto) {
        String data = remoteDeviceCloudFileApi.downloadText(dto).getData();
        response.setCharacterEncoding("utf-8");
        response.setContentType("application/force-download;");
        response.setHeader("Content-disposition", "attachment;filename=" + System.currentTimeMillis() + ".txt");
        PrintWriter writer = null;
        if (StringUtils.isNotBlank(data)) {
            try {
                writer = response.getWriter();
                writer.append(data);
                writer.flush();
            } catch (Exception e) {
                log.error("", e);
            } finally {
                IOUtils.closeQuietly(writer);
            }

        }
    }
}
