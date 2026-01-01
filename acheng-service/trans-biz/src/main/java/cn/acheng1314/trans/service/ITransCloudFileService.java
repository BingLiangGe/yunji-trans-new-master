package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import cn.acheng1314.trans.dto.TransCloudFileDTO;
import cn.acheng1314.trans.dto.TransCloudFilePageDTO;
import cn.acheng1314.trans.dto.TransCloudFileRemoveDTO;
import cn.acheng1314.trans.dto.TransCloudFileUploadDTO;
import cn.acheng1314.trans.entity.TransCloudFile;
import cn.acheng1314.trans.vo.TransCloudFileVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransCloudFileService extends IService<TransCloudFile> {

    /**
     * 自行上传文件至oss，这里进行入库以及扣除网盘
     *
     * @param dto
     */
    String saveFile(TransCloudFileDTO dto);

    void rename(String fileId, String fileName);

    PageVo<TransCloudFileVO> getPage(TransCloudFilePageDTO dto);

    String getFileFormat(String fileName);

    TransCloudFile uploadFile(TransCloudFileUploadDTO dto);

    void delete(TransCloudFileRemoveDTO dto);
}
