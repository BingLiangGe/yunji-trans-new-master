package cn.acheng1314.trans.controller;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransCloudFileDTO;
import cn.acheng1314.trans.dto.TransCloudFilePageDTO;
import cn.acheng1314.trans.dto.TransCloudFileRemoveDTO;
import cn.acheng1314.trans.dto.TransCloudFileRenameDTO;
import cn.acheng1314.trans.entity.TransAsyncTask;
import cn.acheng1314.trans.service.ITransAsyncTaskService;
import cn.acheng1314.trans.service.ITransCloudFileService;
import cn.acheng1314.trans.vo.TransCloudFileVO;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("trans/cloud/file")
public class ITransCloudFileController {

    @Autowired
    private ITransCloudFileService transCloudFileService;

    @Autowired
    private ITransAsyncTaskService transAsyncTaskService;

    @ApiOperation("同步单个音频文件上云")
    @PostMapping("invoke")
    public ResponseWrap<Boolean> invoke(@RequestBody @Validated TransCloudFileDTO dto) {
        log.info("文件云同步 -> 接收请求参数为：{}", JSON.toJSONString(dto));
        String fileId = transCloudFileService.saveFile(dto);
        //如果有传入转写任务编号，记录下转写任务
        if (StringUtils.isNotBlank(dto.getTaskNo())){
            transAsyncTaskService.update(Wrappers.<TransAsyncTask>lambdaUpdate().eq(TransAsyncTask::getTaskNo, dto.getTaskNo()).set(TransAsyncTask::getFileId, fileId));
        }
        return ResponseWrap.<Boolean>instance().ok();
    }

    @PostMapping("rename")
    public ResponseWrap<Void> rename(@RequestBody @Validated TransCloudFileRenameDTO transCloudFileRenameDTO){
        transCloudFileService.rename(transCloudFileRenameDTO.getFileId(), transCloudFileRenameDTO.getFileName());
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("page")
    public ResponseWrap<PageVo<TransCloudFileVO>> page(@RequestBody @Validated TransCloudFilePageDTO dto){
        if (StringUtils.isBlank(dto.getDeviceTag())){
            return ResponseWrap.<PageVo<TransCloudFileVO>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备号不能为空");
        }
        PageVo<TransCloudFileVO> page = transCloudFileService.getPage(dto);
        return ResponseWrap.<PageVo<TransCloudFileVO>>instance().ok(page);
    }

    @PostMapping("delete")
    public ResponseWrap<Void> delete(@RequestBody @Validated TransCloudFileRemoveDTO dto){
        transCloudFileService.delete(dto);
        return ResponseWrap.<Void>instance().ok();
    }
}
