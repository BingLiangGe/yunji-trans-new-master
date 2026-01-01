package cn.acheng1314.app.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.app.security.core.pojo.UserPrincipal;
import cn.acheng1314.device.dto.*;
import cn.acheng1314.device.entity.DeviceCloudFile;
import cn.acheng1314.device.entity.DeviceCloudFolder;
import cn.acheng1314.device.feign.RemoteDeviceCloudFileApi;
import cn.acheng1314.pay.utils.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.github.houbb.heaven.util.util.CollectionUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.util.IOUtils;
import org.apache.poi.util.StringUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("device/cloud")
public class DeviceCloudController {

    @Autowired
    private RemoteDeviceCloudFileApi remoteDeviceCloudFileApi;

    @PostMapping("/syncFile")
    public ResponseWrap<DeviceCloudFolder> sync(@RequestBody DeviceCloudFileInvokeDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserId(userPrincipal.getUserId());
        return remoteDeviceCloudFileApi.sync(dto);
    }

    @PostMapping("/page")
    public ResponseWrap<PageVo<DeviceCloudFile>> page(@RequestBody DeviceCloudFilePageDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserId(userPrincipal.getUserId());
        return remoteDeviceCloudFileApi.page(dto);
    }

    @PostMapping("/delFile")
    public ResponseWrap<Void> del(@RequestBody DeviceCloudFileDelDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserId(userPrincipal.getUserId());
        return remoteDeviceCloudFileApi.del(dto);
    }

    @PostMapping("/rename")
    ResponseWrap<Void> rename(@RequestBody DeviceCloudFileRenameDTO dto, @AuthenticationPrincipal UserPrincipal userPrincipal) {
        dto.setUserId(userPrincipal.getUserId());
        return remoteDeviceCloudFileApi.rename(dto);
    }

    @PostMapping("/getJSONFile")
    public void getJSONFile(@RequestBody DeviceCloudFileJSONDTO dto, HttpServletResponse response, @AuthenticationPrincipal UserPrincipal userPrincipal) throws IOException {
        dto.setUserId(userPrincipal.getUserId());
        List<DeviceCloudFile> list = remoteDeviceCloudFileApi.getJSONFile(dto).getData();
        if (CollectionUtil.isNotEmpty(list)) {
            log.info("文件数量:{}", list.size());
//            InputStream is = null;
//            ServletOutputStream outputStream = null;
//            BufferedOutputStream buff = null;
            PrintWriter writer = null;
            try {
                response.setCharacterEncoding("utf-8");
                response.setContentType("application/json; charset=utf-8");
                response.setHeader("Content-disposition", "attachment;filename=" + System.currentTimeMillis() + ".json");
                writer = response.getWriter();

                String json = JSONObject.toJSONString(list);
//
//                //list字节流
//                is = new ByteArrayInputStream(json.getBytes());
//                response.setContentLength(json.length());
//                int byteRead;
//
//                //response输出流
//                outputStream = response.getOutputStream();
//
//                //response输出流buffer区
//                buff = new BufferedOutputStream(outputStream);
//
//                //读取字节流，并且塞入缓冲区
//                while ((byteRead = is.read()) != -1) {
//                    buff.write(byteRead);
//                }
//                buff.write(json.getBytes(StandardCharsets.UTF_8));
                writer.append(json);
                writer.flush();
            } catch (Exception e) {
                log.error("", e);
            } finally {
//                IOUtils.closeQuietly(buff);
//                IOUtils.closeQuietly(outputStream);
//                IOUtils.closeQuietly(is);
                IOUtils.closeQuietly(writer);
            }
        }
    }


}
