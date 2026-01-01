package cn.acheng1314.admin.controller;


import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.dto.TransIpRecordHomeStatementDTO;
import cn.acheng1314.trans.feign.RemoteTransIpRecordApi;
import cn.acheng1314.trans.vo.LangTopHistoryVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("trans/ip/record")
@Slf4j
public class TransIpRecordController {

    @Autowired
    private RemoteTransIpRecordApi transIpRecordApi;

    /**
     * 获取首页数据
     * @param dto
     * @return
     */
    @PostMapping("home/statement")
    public ResponseWrap<Map<String, Object>> homeStatement(@RequestBody TransIpRecordHomeStatementDTO dto){
        return transIpRecordApi.homeStatement(dto);
    }

    /**
     * 获取省级数据
     * @param dto
     * @return
     */
    @PostMapping("province/statement")
    public ResponseWrap<Map<String, Object>> provinceStatement(@RequestBody TransIpRecordHomeStatementDTO dto){
        return transIpRecordApi.provinceStatement(dto);
    }

    /**
     * 获取市级数据
     * @param dto
     * @return
     */
    @PostMapping("city/statement")
    public ResponseWrap<Map<String, Object>> cityStatement(@RequestBody TransIpRecordHomeStatementDTO dto){
        return transIpRecordApi.cityStatement(dto);
    }

    /**
     * 获取语言排行榜历史记录
     * @param vo
     * @return
     */
    @PostMapping("getLangTopHistory")
    public ResponseWrap<List<IpLangTopDTO>> getLangTopHistory(@RequestBody LangTopHistoryVO vo){
        return transIpRecordApi.getLangTopHistory(vo);
    }

    /**
     * 获取语言排行榜今日记录
     * @param vo
     * @return
     */
    @PostMapping("getLangTopToday")
    public ResponseWrap<List<IpLangTopDTO>> getLangTopToday(@RequestBody LangTopHistoryVO vo){
        return transIpRecordApi.getLangTopToday(vo);
    }


}
