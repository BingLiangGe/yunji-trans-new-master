package cn.acheng1314.trans.service;

import cn.acheng1314.trans.entity.TransOssFile;
import com.baomidou.mybatisplus.extension.service.IService;

public interface ITransOssFileService extends IService<TransOssFile> {

    TransOssFile getOssFile(String prefix);

    TransOssFile getOssFile(String prefix, String suffix);

}
