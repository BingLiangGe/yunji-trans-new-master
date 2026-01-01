package cn.acheng1314.trans.service;

import acheng1314.cn.model.PageVo;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.TransDocDetailDTO;
import cn.acheng1314.trans.dto.TransDocReqDTO;
import cn.acheng1314.trans.dto.TTFileResDTO;
import cn.acheng1314.trans.dto.TransDocTransDTO;
import cn.acheng1314.trans.entity.TransDocument;
import cn.acheng1314.trans.vo.TransDocDetailVO;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransDocumentService extends IService<TransDocument> {

    /**
     * 根据ossClient下载文件
     * @param dto
     * @return
     * @throws Exception
     */
    TTFileResDTO transDoc(TransDocReqDTO dto) throws Exception;

    /**
     * 根据文件地址下载文件
     * @param dto
     * @return
     */
    TTFileResDTO transDoc(TransDocTransDTO dto);

    TransDocDetailVO detail(TransDocDetailDTO dto);

}
