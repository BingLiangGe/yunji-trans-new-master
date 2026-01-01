package cn.acheng1314.trans.controller;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.dto.TransIpRecordAddDTO;
import cn.acheng1314.trans.dto.TransIpRecordHomeStatementDTO;
import cn.acheng1314.trans.enums.IpRecordTypeEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.service.ITransIpRecordService;
import cn.acheng1314.trans.vo.LangTopHistoryVO;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("trans/ip/record")
@Slf4j
public class TransIpRecordController {

    @Autowired
    private ITransIpRecordService transIpRecordService;

    @PostMapping("add")
    public ResponseWrap<Void> add(@RequestBody TransIpRecordAddDTO dto){
        transIpRecordService.saveByAsync(dto.getIp(), IpRecordTypeEnum.getRecordType(dto.getType()), dto.getDeviceTag(), dto.isNeedAddOnline(), LocalDateTime.now(), System.currentTimeMillis()+"");
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("home/statement")
    public ResponseWrap<Map<String, Object>> homeStatement(@RequestBody TransIpRecordHomeStatementDTO dto){
        return transIpRecordService.homeStatement(dto);
    }

    @SneakyThrows
    @RequestMapping("province/statement")
    public ResponseWrap<Map<String, Object>> provinceStatement(@RequestBody TransIpRecordHomeStatementDTO dto){
        Map<String, Object> provinceStatement = transIpRecordService.getProvinceStatement(dto.getCountryCode());
        return ResponseWrap.<Map<String, Object>>instance().ok(provinceStatement);
    }

    @SneakyThrows
    @RequestMapping("city/statement")
    public ResponseWrap<Map<String, Object>> cityStatement(@RequestBody TransIpRecordHomeStatementDTO dto){
        Map<String, Object> cityStatement = transIpRecordService.getCityStatement(dto.getCountryCode(), dto.getProvinceId());
        return ResponseWrap.<Map<String, Object>>instance().ok(cityStatement);
    }

    @RequestMapping("add/lang")
    public ResponseWrap<Void> addLangType(String ip, Long fromId, Long toId, String deviceTag){
        transIpRecordService.updateLangTop(ip, fromId, toId, WebSocketServerEnum.tt, deviceTag);
        return ResponseWrap.<Void>instance().ok();
    }

    @PostMapping("getLangTopHistory")
    public ResponseWrap<List<IpLangTopDTO>> getLangTopHistory(@RequestBody LangTopHistoryVO vo){
        return ResponseWrap.<List<IpLangTopDTO>>instance().ok(transIpRecordService.getLangTopHistory(vo));
    }

    @PostMapping("getLangTopToday")
    public ResponseWrap<List<IpLangTopDTO>> getLangTopToday(@RequestBody LangTopHistoryVO vo){
        return ResponseWrap.<List<IpLangTopDTO>>instance().ok(transIpRecordService.getLangTopToday(vo));
    }
}
