package cn.acheng1314.device.mapper;

import cn.acheng1314.device.dto.voice.VoiceBuyInfoPageDTO;
import cn.acheng1314.device.entity.VoiceBuyInfo;
import cn.acheng1314.device.vo.VoiceBuyDetail;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.apache.ibatis.annotations.Param;

public interface VoiceBuyInfoMapper extends BaseMapper<VoiceBuyInfo> {

    IPage<VoiceBuyDetail> selectVoiceBuyInfoPage(Page<Object> objectPage, @Param("param") VoiceBuyInfoPageDTO dto);
}
