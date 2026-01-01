package cn.acheng1314.device.service.impl;

import acheng1314.cn.model.PageVo;
import cn.acheng1314.device.dto.ServeDocPageDTO;
import cn.acheng1314.device.entity.ServeDoc;
import cn.acheng1314.device.mapper.ServeDocMapper;
import cn.acheng1314.device.service.IServeDocService;
import cn.acheng1314.device.vo.ServiceDocVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service("serveDocService")
@Slf4j
public class ServeDocServiceImpl extends ServiceImpl<ServeDocMapper, ServeDoc> implements IServeDocService {

    @Override
    public PageVo<ServiceDocVO> getPage(ServeDocPageDTO dto) {
        //构建分页查询
        Long endPageSize = dto.getPageNum() * dto.getPageSize().longValue();
        Long startPageSize = (dto.getPageNum() - 1) * dto.getPageSize().longValue();

        //查询列表
        List<ServiceDocVO> list = baseMapper.getDocList(dto, endPageSize, startPageSize);
        //封装为Page返回对象
        PageVo<ServiceDocVO> pageVo = new PageVo<>();
        pageVo.setData(list);
        pageVo.setPageNum(Long.valueOf(dto.getPageNum()));
        pageVo.setPageSize(Long.valueOf(dto.getPageSize()));
        //总数
        pageVo.setTotal(baseMapper.getDocCount(dto));
        return pageVo;
    }
}
