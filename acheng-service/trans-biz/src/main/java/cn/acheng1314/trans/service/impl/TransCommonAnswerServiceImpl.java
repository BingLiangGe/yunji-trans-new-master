package cn.acheng1314.trans.service.impl;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.trans.dto.TransCommonAnswerAddDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerDeleteDTO;
import cn.acheng1314.trans.dto.TransCommonAnswerUpdateDTO;
import cn.acheng1314.trans.entity.TransCommonAnswer;
import cn.acheng1314.trans.mapper.TransCommonAnswerMapper;
import cn.acheng1314.trans.service.ITransCommonAnswerService;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.Objects;

@Service
public class TransCommonAnswerServiceImpl extends ServiceImpl<TransCommonAnswerMapper, TransCommonAnswer> implements ITransCommonAnswerService {

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Override
    public ResponseWrap<Void> update(TransCommonAnswerUpdateDTO dto) {

        boolean update = this.update(Wrappers.<TransCommonAnswer>lambdaUpdate()
                .eq(TransCommonAnswer::getId, dto.getId())
                .set(StringUtils.isNotBlank(dto.getAnswer()), TransCommonAnswer::getAnswer, dto.getAnswer()));
        if (update){
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "更新失败！");
    }

    @Override
    public ResponseWrap<Void> add(TransCommonAnswerAddDTO dto) {

        if (StringUtils.isBlank(dto.getDeviceTag()) && Objects.equals(dto.getRegionId(), null)){
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备渠道不能为空");
        }

        //根据设备号获取设备对应渠道
        if (StringUtils.isNotBlank(dto.getDeviceTag())){

            Device device = remoteDeviceApi.getDeviceByTag(new GetDeviceByTagDTO().builder().deviceTag(dto.getDeviceTag()).build()).getData();

            if (null == device){
                return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备不存在");
            }
            dto.setRegionId(device.getRegionId());
        }

        TransCommonAnswer transCommonAnswer = this.getOne(Wrappers.<TransCommonAnswer>lambdaQuery()
                .eq(TransCommonAnswer::getAnswer, dto.getAnswer())
                .eq(TransCommonAnswer::getQuestion, dto.getQuestion())
                .eq(TransCommonAnswer::getRegionId, dto.getRegionId()));

        if (null != transCommonAnswer){
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "该回答已经存在");
        }

        transCommonAnswer = JSONObject.parseObject(JSONObject.toJSONString(dto), TransCommonAnswer.class);

        if (null == transCommonAnswer) {
            return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "参数异常");
        }


        boolean save = this.save(transCommonAnswer);

        if (save){
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "添加失败！");
    }

    @Override
    public ResponseWrap<Void> delete(TransCommonAnswerDeleteDTO dto) {

        boolean delete = this.removeById(dto.getId());

        if (delete) {
            return ResponseWrap.<Void>instance().ok();
        }
        return ResponseWrap.<Void>instance().initHttpCode(HttpStatus.BAD_REQUEST, "删除失败！");
    }
}
