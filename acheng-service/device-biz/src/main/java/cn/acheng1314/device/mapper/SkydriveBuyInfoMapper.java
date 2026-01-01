package cn.acheng1314.device.mapper;

import cn.acheng1314.device.dto.skydrive.SkydriveBuyInfoPageDTO;
import cn.acheng1314.device.entity.SkydriveBuyInfo;
import cn.acheng1314.device.vo.SkydriveBuyDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

public interface SkydriveBuyInfoMapper extends BaseMapper<SkydriveBuyInfo> {

    IPage<SkydriveBuyDetail> selectSkydriveBuyInfoPage(Page<Object> objectPage, @Param("param") SkydriveBuyInfoPageDTO dto);
}
