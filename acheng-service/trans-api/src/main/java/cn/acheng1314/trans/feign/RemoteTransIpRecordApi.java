package cn.acheng1314.trans.feign;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.dto.TransIpRecordAddDTO;
import cn.acheng1314.trans.dto.TransIpRecordHomeStatementDTO;
import cn.acheng1314.trans.vo.LangTopHistoryVO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Map;

@FeignClient(contextId = "remoteTransIpRecordApi", value = "acheng-trans")
public interface RemoteTransIpRecordApi {

    @PostMapping("trans/ip/record/add")
    ResponseWrap add(@RequestBody TransIpRecordAddDTO dto);

    @PostMapping("trans/ip/record/home/statement")
    ResponseWrap<Map<String, Object>> homeStatement(@RequestBody TransIpRecordHomeStatementDTO dto);

    @RequestMapping("trans/ip/record/province/statement")
    ResponseWrap<Map<String, Object>> provinceStatement(@RequestBody TransIpRecordHomeStatementDTO dto);

    @RequestMapping("trans/ip/record/city/statement")
    ResponseWrap<Map<String, Object>> cityStatement(@RequestBody TransIpRecordHomeStatementDTO dto);

    @PostMapping("trans/ip/record/getLangTopHistory")
    ResponseWrap<List<IpLangTopDTO>> getLangTopHistory(@RequestBody LangTopHistoryVO vo);

    @PostMapping("trans/ip/record/getLangTopToday")
    ResponseWrap<List<IpLangTopDTO>> getLangTopToday(@RequestBody LangTopHistoryVO vo);
}
