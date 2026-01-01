package cn.acheng1314.trans.service;

import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.trans.dto.CountryProvinceCityDTO;
import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.dto.TransIpRecordHomeStatementDTO;
import cn.acheng1314.trans.entity.TransIpRecord;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.enums.IpRecordTypeEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.vo.LangTopHistoryVO;
import com.baomidou.mybatisplus.extension.service.IService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ITransIpRecordService extends IService<TransIpRecord> {


    /**
     * 异步保存ip信息
     * @return
     */
    void saveByAsync(String ip, IpRecordTypeEnum typeEnum, String deviceTag, boolean needAddOnline, LocalDateTime ipRecordTime, String sessionId);

    /**
     * 增加在线用户数量
     * @param transIpRecord
     * @param city
     */
    void addOnlineUser(TransIpRecord transIpRecord, CountryProvinceCityDTO city, boolean needAddOnline, String sessionId);

    /**
     * 获取首页统计数据
     * @param dto
     * @return
     */
    ResponseWrap<Map<String, Object>> homeStatement(TransIpRecordHomeStatementDTO dto);

    /**
     * 更新语言排行榜
     * @param ip
     * @param fromId
     * @param toId
     * @param typeEnum
     * @param deviceTag
     */
    void updateLangTop(String ip, Long fromId, Long toId, WebSocketServerEnum typeEnum, String deviceTag);

    /**
     * 获取省份统计数据
     * @param countryCode
     * @return
     */
    Map<String, Object> getProvinceStatement(String countryCode);

    /**
     * 获取市级统计数据
     * @param countryCode
     * @param provinceId
     * @return
     */
    Map<String, Object> getCityStatement(String countryCode, Integer provinceId);

    /**
     * 在线人数减一
     * @param ip
     * @param typeEnum
     * @param deviceTag
     */
    void conOnlineUser(String ip, IpRecordTypeEnum typeEnum, String deviceTag, String sessionId);

    /**
     * 获取语言排行榜历史记录
     * @return
     */
    List<IpLangTopDTO> getLangTopHistory(LangTopHistoryVO vo);

    List<IpLangTopDTO> getLangTopToday(LangTopHistoryVO vo);

    /**
     * 更新国家排行榜
     */
    void updateCountryTop(String countryCode, Long cityId, Long provId, int number);

}
