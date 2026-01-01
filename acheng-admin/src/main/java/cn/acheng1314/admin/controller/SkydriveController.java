package cn.acheng1314.admin.controller;

import acheng1314.cn.exceptions.NotFoundException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.skydrive.SkydriveBuyInfoPageDTO;
import cn.acheng1314.device.dto.skydrive.SkydriveUseLogPageDTO;
import cn.acheng1314.device.entity.DeviceSkydriveUseLog;
import cn.acheng1314.device.feign.RemoteSkydriveApi;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletResponse;
import java.io.*;

@RestController
@Api(tags = "网盘查询")
@RequestMapping("/skydrive")
@Slf4j
public class SkydriveController {

    @Autowired
    private RemoteSkydriveApi remoteSkydriveApi;

    @ApiOperation(value = "分页查询网盘购买记录")
    @PostMapping("/buy/page")
    public ResponseWrap buyPage(@Validated @RequestBody SkydriveBuyInfoPageDTO dto) {
        return remoteSkydriveApi.buyPage(dto);
    }

    @ApiOperation(value = "分页查询网盘使用记录")
    @PostMapping("/log/page")
    public ResponseWrap logPage(@Validated @RequestBody SkydriveUseLogPageDTO dto) {
        return remoteSkydriveApi.logPage(dto);
    }

    @ApiOperation(value = "导出文件")
    @GetMapping("/export/{id}")
    @SneakyThrows
    public void export(@PathVariable("id") String id, HttpServletResponse response) {
        ResponseWrap<DeviceSkydriveUseLog> responseWrap = remoteSkydriveApi.getSkydriveLogById(id);
        if (!HttpStatus.OK.equals(responseWrap.getCode())) {
            throw new NotFoundException("文件信息不存在！");
        }
        DeviceSkydriveUseLog useLog = responseWrap.getData();
        //TODO: 从oss获取文件信息流文件信息
        InputStream is = null;
        response.setHeader("content-type", "application/octet-stream");
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=" + useLog.getFileName());
        byte[] buff = new byte[1024];
        BufferedInputStream bis = null;
        try {
            OutputStream os = response.getOutputStream();
            bis = new BufferedInputStream(is);
            int temp = bis.read(buff);
            while (temp != -1) {
                os.write(buff, 0, buff.length);
                os.flush();
                temp = bis.read(buff);
            }
        } catch (IOException e) {
            log.error("获取文件失败异常：{}", e);
            throw new NotFoundException("获取文件失败异常！");
        } finally {
            if (null != bis) {
                try {
                    bis.close();
                } catch (IOException e) {
                    log.error("关闭流异常：{}", e);
                    throw new NotFoundException("关闭流异常！");
                }
            }
        }
    }

}
