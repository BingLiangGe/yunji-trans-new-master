package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.entity.TransOssFile;
import cn.acheng1314.trans.mapper.TransOssFileMapper;
import cn.acheng1314.trans.service.ITransOssFileService;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("transOssFileService")
public class TransOssFileServiceImpl extends ServiceImpl<TransOssFileMapper, TransOssFile> implements ITransOssFileService {
    @Override
    public TransOssFile getOssFile(String prefix) {
        List<TransOssFile> list = list(Wrappers.<TransOssFile>lambdaQuery().eq(TransOssFile::getPrefix, prefix));
        if (CollectionUtils.isEmpty(list)) return null;
        return list.get(0);
    }

    @Override
    public TransOssFile getOssFile(String prefix, String suffix) {
        return getOne(Wrappers.<TransOssFile>lambdaQuery().eq(TransOssFile::getPrefix, prefix).eq(TransOssFile::getSuffix, suffix));
    }
}
