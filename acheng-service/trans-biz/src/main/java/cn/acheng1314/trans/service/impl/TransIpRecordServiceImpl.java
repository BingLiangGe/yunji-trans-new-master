package cn.acheng1314.trans.service.impl;


import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.IpAddressResponse;
import acheng1314.cn.model.ResponseWrap;
import acheng1314.cn.util.DateUtil;
import acheng1314.cn.util.IpAddressUtil;
import cn.acheng1314.data.utils.LuaUtil;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.netty.pojo.Session;
import cn.acheng1314.trans.dto.CountryProvinceCityDTO;
import cn.acheng1314.trans.dto.IpLangTopDTO;
import cn.acheng1314.trans.dto.TransIpRecordHomeStatementDTO;
import cn.acheng1314.trans.entity.*;
import cn.acheng1314.trans.enums.AreaTypeEnum;
import cn.acheng1314.trans.enums.IpRecordTypeEnum;
import cn.acheng1314.trans.enums.WebSocketServerEnum;
import cn.acheng1314.trans.mapper.TransIpRecordMapper;
import cn.acheng1314.trans.service.*;
import cn.acheng1314.trans.translation.common.constants.RedisPackagePrefixKey;
import cn.acheng1314.trans.translation.common.constants.RedisPrefixKey;
import cn.acheng1314.trans.translation.common.lua.CityLangTopLuaServer;
import cn.acheng1314.trans.translation.common.lua.LangTopLuaServer;
import cn.acheng1314.trans.vo.LangTopHistoryVO;
import cn.acheng1314.trans.vo.TransStatisticsByDayVO;
import cn.acheng1314.trans.components.SessionComponent;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ZSetOperations;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@Slf4j
@Service
public class TransIpRecordServiceImpl extends ServiceImpl<TransIpRecordMapper, TransIpRecord> implements ITransIpRecordService {

    @Autowired
    private ITransCountryRecordService transCountryRecordService;

    @Autowired
    private ITransProvinceRecordService transProvinceRecordService;

    @Autowired
    private ITransCityRecordService transCityRecordService;

    @Autowired
    private LuaUtil luaUtil;

    @Autowired
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private RemoteDeviceApi deviceApi;

    @Autowired
    private ITransStatisticsService transStatisticsService;

    @Autowired
    private LangTopLuaServer langTopLuaServer;

    @Autowired
    private CityLangTopLuaServer cityLangTopLuaServer;

    @Autowired
    private ITransLangService transLangService;

    @Autowired
    private ITransLangStatisticsService transLangStatisticsService;

    @Autowired
    private SessionComponent sessionComponent;

    private final List<String> knowUser = new Vector<>();

    private boolean removeKnowUser(String tag){
        return knowUser.remove(tag);
    }

    private void addKnowUser(String tag){
        knowUser.add(tag);
    }


    private final static DateTimeFormatter start = DateTimeFormatter.ofPattern("yyyy-MM-dd 00:00:00");
    private final static DateTimeFormatter end = DateTimeFormatter.ofPattern("yyyy-MM-dd 23:59:59");

    //{"provName":"广东省","cityName":"广州","lon":"113.763","countryName":"中国","lat":"23.379","status":true}
//    public static void main(String[] args) {
//
//        Date date = new Date();
//        for (int i = 0; i < 100; i++) {
//            int finalI = i;
//            new Thread(() -> {
//                System.out.println("开始请求时间 ：" + date);
//                IpAddressResponse ipAddressResponse = IpAddressUtil.ipApi("207.226.141.205");
//                System.out.println(JSONObject.toJSON(ipAddressResponse));
//                System.out.println("结束时间：" + new Date() + "访问次数：" + finalI);
//            }).start();
//        }
//    }

    @Override
    public ResponseWrap<Map<String, Object>> homeStatement(TransIpRecordHomeStatementDTO dto) {
        HashMap<String, Object> result = new HashMap<>();

        List<TransCountryRecord> transCountryRecords = transCountryRecordService.list();

        //获取各地在线人数
        List<Map<String, Object>> onlineUser = getOnlineUser(transCountryRecords);
        result.put("onlineUser", onlineUser);

        //国家在线排行榜
        List<Map<String, Object>> countryTop = getOnlineCountryTop(transCountryRecords);
        result.put("countryTop", countryTop);

        //国家语言排行榜
        List<IpLangTopDTO> countryLangTop = getCountryLangTop(transCountryRecords);
        result.put("countryLangTop", countryLangTop);

        //获取过去7天在线人数历史数据
        String startDate = DateUtil.getPastDate(7).concat(" 00:00:00");
        String endDate = DateUtil.getPastDate(1).concat(" 23:59:59");
        result.put("transStatisticByDay", transStatisticsService.statisticsCountryByDay(startDate, endDate, "CN"));

        //获取今日活跃人数
        Object maxOnlineUser = getMaxOnlineUser();
        result.put("maxOnline", maxOnlineUser);
        return ResponseWrap.<Map<String, Object>>instance().ok(result);
    }

    @Override
    @SneakyThrows
    public Map<String, Object> getProvinceStatement(String countryCode) {
        if (StringUtils.isEmpty(countryCode)) {
            throw new ValidFailedException("参数错误");
        }
        HashMap<String, Object> result = new HashMap<>();

        List<TransProvinceRecord> provinceListByCode = transCountryRecordService.getProvinceListByCode(countryCode);

        //获取每个省份在线人数
        List<Map<String, Object>> provinceOnline = getProvinceOnline(countryCode, provinceListByCode);
        result.put("provinceOnline", provinceOnline);

        //获取省份在线人数排行榜
        List<HashMap<String, Object>> provinceTop = getOnlineProvinceTop(countryCode, provinceListByCode);
        result.put("provinceTop", provinceTop);

        //获取当前国家在线人数
        Long count = luaUtil.countScore(RedisPackagePrefixKey.MAX_COUNTRY.concat(countryCode));
        result.put("onlineUser", count);

        //获取省级语言排行榜
        List<Map<String, String>> langTop = getProvinceLangTop(countryCode, provinceListByCode);
        result.put("provinceLangTop", langTop);

        //获取过去7天在线人数历史数据
        String startDate = DateUtil.getPastDate(7).concat(" 00:00:00");
        String endDate = DateUtil.getPastDate(1).concat(" 23:59:59");
        result.put("transStatisticByDay", transStatisticsService.statisticsCountryByDay(startDate, endDate, countryCode));

        return result;
    }

    public Map<String, Object> getCityStatement(String countryCode, Integer provinceId) {
        Map<String, Object> result = new HashMap<>();

        List<TransCityRecord> list = transCityRecordService.list(Wrappers.<TransCityRecord>lambdaQuery().eq(TransCityRecord::getProvinceId, provinceId));

        //获取每个城市在线人数
        List<Map<String, Object>> provinceOnline = getCityOnline(countryCode, list);
        result.put("cityOnline", provinceOnline);

        //获取市级在线人数排行榜
        List<HashMap<String, Object>> provinceTop = getOnlineCityTop(countryCode, list);
        result.put("cityTop", provinceTop);

        //获取当前市级在线人数
        Long count = getCityScore(countryCode, list);
        result.put("onlineUser", count);

        List<Map<String, String>> cityLangTop = getCityLangTop(countryCode, list);
        result.put("cityLangTop", cityLangTop);

        //获取当前省份最近7天
        List<TransStatisticsByDayVO> provinceStatistics = getProvinceStatistics(provinceId);
        result.put("provinceStatistics", provinceStatistics);

        return result;
    }

    private Long getCityScore(String countryCode, List<TransCityRecord> list) {
        long result = 0L;
        for (TransCityRecord city : list) {
            Double score = redisTemplate.opsForZSet().score(RedisPackagePrefixKey.MAX_CITY.concat(countryCode), city.getId().toString());
            if (!Objects.equals(score, null))
                result += score.longValue();
        }
        return result;
    }


    @SneakyThrows
    @Override
    public List<IpLangTopDTO> getLangTopHistory(LangTopHistoryVO vo) {
        AreaTypeEnum areaTypeEnum = AreaTypeEnum.getType(vo.getAreaType());
        List<IpLangTopDTO> ipLangTopDTO;
        switch (areaTypeEnum) {
            case PROVINCE:
                ipLangTopDTO = transLangStatisticsService.langStatisticsCityByDay(vo.getProvinceId(), vo.getStartDate(), vo.getEndDate());
                break;
            case COUNTRY:
                ipLangTopDTO = transLangStatisticsService.langStatisticsProvinceByDay(vo.getCountryCode(), vo.getStartDate(), vo.getEndDate());
                break;
            default:
                ipLangTopDTO = transLangStatisticsService.langStatisticsCountryByDay("", vo.getStartDate(), vo.getEndDate());
                break;
        }
        return ipLangTopDTO;
    }

    private List<IpLangTopDTO> coverCityIpLangTopDTO(List<Map<String, String>> cityLangTop) {
        List<IpLangTopDTO> result = new ArrayList<>();
        cityLangTop.forEach(cityLang -> {
            IpLangTopDTO ipLangTopDTO = new IpLangTopDTO();
            ipLangTopDTO.setCityName(cityLang.get("provinceName"));
            ipLangTopDTO.setFromLangName(cityLang.get("fromName"));
            ipLangTopDTO.setToLangName(cityLang.get("toName"));
            ipLangTopDTO.setScore(Integer.parseInt(cityLang.get("score")));
            result.add(ipLangTopDTO);
        });
        return result;
    }

    private List<IpLangTopDTO> coverCountryIpLangTopDTO(List<Map<String, String>> cityLangTop) {
        List<IpLangTopDTO> result = new ArrayList<>();
        cityLangTop.forEach(cityLang -> {
            IpLangTopDTO ipLangTopDTO = new IpLangTopDTO();
            ipLangTopDTO.setProvinceName(cityLang.get("provinceName"));
            ipLangTopDTO.setFromLangName(cityLang.get("fromName"));
            ipLangTopDTO.setToLangName(cityLang.get("toName"));
            ipLangTopDTO.setScore(Integer.parseInt(cityLang.get("score")));
            result.add(ipLangTopDTO);
        });
        return result;
    }


    @SneakyThrows
    @Override
    public List<IpLangTopDTO> getLangTopToday(LangTopHistoryVO vo) {
        AreaTypeEnum areaTypeEnum = AreaTypeEnum.getType(vo.getAreaType());
        List<IpLangTopDTO> ipLangTopDTO;
        switch (areaTypeEnum) {
            case PROVINCE:
                List<TransCityRecord> list = transCityRecordService.list(Wrappers.<TransCityRecord>lambdaQuery().eq(TransCityRecord::getProvinceId, vo.getProvinceId()));
                List<Map<String, String>> cityLangTop = getCityLangTop(vo.getCountryCode(), list);
                if (CollectionUtils.isEmpty(cityLangTop)) {
                    return new ArrayList<>();
                }
                ipLangTopDTO = coverCityIpLangTopDTO(cityLangTop);
                break;
            case COUNTRY:
                List<TransProvinceRecord> provinceListByCode = transCountryRecordService.getProvinceListByCode(vo.getCountryCode());
                List<Map<String, String>> provinceLangTop = getProvinceLangTop(vo.getCountryCode(), provinceListByCode);
                if (CollectionUtils.isEmpty(provinceLangTop)) {
                    return new ArrayList<>();
                }
                ipLangTopDTO = coverCountryIpLangTopDTO(provinceLangTop);
                break;
            default:
                List<TransCountryRecord> transCountryRecords = transCountryRecordService.list();
                ipLangTopDTO = getCountryLangTop(transCountryRecords);
                break;
        }
        return ipLangTopDTO;
    }

    @Async("myExecutors")
    @Override
    public void saveByAsync(String ip, IpRecordTypeEnum typeEnum, String deviceTag, boolean needAddOnline, LocalDateTime ipRecordTime, String sessionId) {
        if (StringUtils.isEmpty(ip)) {
            log.info("ip转换地址失败，错误原因：ip为空，设备号为{}", deviceTag);
            return;
        }
        addKnowUser(deviceTag.concat(sessionId));

        //获取反查询ip对象
        TransIpRecord transIpRecord = getIpRecordByIp(ip, typeEnum, deviceTag);
        if (null == transIpRecord) {
            return;
        }
        //指定ip保存记录
        if (null != ipRecordTime) {
            transIpRecord.setCreateTime(ipRecordTime);
        }
        //记录地理信息
        CountryProvinceCityDTO city = transCountryRecordService.saveCountryProvinceCity(transIpRecord.getCountry(),
                transIpRecord.getCode(),
                transIpRecord.getProv(),
                transIpRecord.getCity(),
                transIpRecord.getLon(),
                transIpRecord.getLat());
        addOnlineUser(transIpRecord, city, needAddOnline, sessionId);
        this.save(transIpRecord);
    }

    /**
     * 增加在线用户数量
     */
    @Override
    public void addOnlineUser(TransIpRecord transIpRecord, CountryProvinceCityDTO city, boolean needAddOnline, String sessionId) {
        //是否需要更新当前在线人数
        if (needAddOnline) {
            //更新国家在线值
            log.info("-------更新在线人数，上线IP:{}, 设备号:{}", transIpRecord.getIp(), transIpRecord.getDeviceTag());
            updateCountryTop(transIpRecord.getCode(), city.getCity().getId(), city.getProvince().getId(), 1);
        }
        LocalDateTime now = LocalDateTime.now();
        String startTime = now.format(start);
        String endTime = now.format(end);
        if (!needAddOnline) {
            startTime = transIpRecord.getCreateTime().format(start);
            endTime = transIpRecord.getCreateTime().format(end);
        }
        List<TransIpRecord> list = this.list(Wrappers.<TransIpRecord>lambdaQuery()
                .eq(TransIpRecord::getDeviceTag, transIpRecord.getDeviceTag())
                .between(TransIpRecord::getCreateTime, startTime, endTime)
                .last("limit 0,1"));
        //如果当前有记录 不更新最大活跃值
        if (!CollectionUtils.isEmpty(list)) {
            return;
        }

        if (transIpRecord.getType().equals(IpRecordTypeEnum.TRANS.getType())) {
            Session session = sessionComponent.getSession(sessionId);
            boolean isKnow = removeKnowUser(transIpRecord.getDeviceTag().concat(sessionId));
            if (isKnow) {
                updateTop(transIpRecord, city);
            }
            //翻译时记录在线人数
            updateOnlineUser();
        }
    }

    @Async
    public void conOnlineUser(String ip, IpRecordTypeEnum typeEnum, String deviceTag, String sessionId) {
        //未知ip不扣除正常下线
        boolean isKnow = removeKnowUser(deviceTag.concat(sessionId));
        if (!isKnow) {
            return;
        }

        if (StringUtils.isEmpty(ip) || StringUtils.isEmpty(deviceTag)) {
            log.info("---------------在线人数减1失败，ip地址为{},设备号为：{}", ip, deviceTag);
            return;
        }

        TransIpRecord ipRecordByIp = null;
        //先查询数据库，如果数据库中没有再去调用三方接口
        List<TransIpRecord> list = this.list(Wrappers.<TransIpRecord>lambdaQuery()
                .eq(TransIpRecord::getIp, ip)
                .orderByDesc(TransIpRecord::getCreateTime).last("limit 0,1"));
        if (!CollectionUtils.isEmpty(list)) {
            ipRecordByIp = list.get(0);
        }
        if (null == ipRecordByIp) {
            ipRecordByIp = getIpRecordByIp(ip, typeEnum, deviceTag);
        }
        if (null == ipRecordByIp) {
            log.info("--------------在线人数减1失败，未找到对应城市，ip地址为{}, 设备号为{}", ip, deviceTag);
            return;
        }
        CountryProvinceCityDTO countryProCityByCityName = transCountryRecordService.getCountryProCityByCityName(ipRecordByIp.getCity());
        if (null == countryProCityByCityName) {
            log.info("--------------国家在线人数减1失败,未找到ip对应城市信息, ip地址为:{}", ip);
            return;
        }
        ipRecordByIp.setDeviceTag(deviceTag);
        ipRecordByIp.setType(typeEnum.getType());
        log.info("-------更新在线人数，下线IP:{}, 设备号:{}", ip, deviceTag);
        updateCountryTop(ipRecordByIp.getCode(), countryProCityByCityName.getCity().getId(), countryProCityByCityName.getProvince().getId(), -1);
    }

    /**
     * 更新排行榜
     */
    private void updateTop(TransIpRecord transIpRecord, CountryProvinceCityDTO city) {

        //更新国家活跃度
        updateMaxTop(transIpRecord.getCode(), city.getCity().getId(), city.getProvince().getId());
    }

    private void updateMaxTop(String countryCode, Long cityId, Long provId) {
        if (countryCode.equals("CN")) {
            redisTemplate.opsForZSet().incrementScore(RedisPackagePrefixKey.MAX_CITY.concat(countryCode), cityId.toString(), 1);
        }
        redisTemplate.opsForZSet().incrementScore(RedisPackagePrefixKey.MAX_COUNTRY.concat(countryCode), provId.toString(), 1);
    }

    /**
     * 更新语言排行榜
     */
    @Async
    @Override
    public void updateLangTop(String ip, Long fromId, Long toId, WebSocketServerEnum typeEnum, String deviceTag) {
        //查询ip是否拥有记录
        TransIpRecord transIpRecord = this.getOne(Wrappers.<TransIpRecord>lambdaQuery().eq(TransIpRecord::getIp, ip).last("limit 0,1"));
        if (null == transIpRecord) {
            return;
        }
        TransProvinceRecord provinceRecord = transProvinceRecordService.getOne(Wrappers.<TransProvinceRecord>lambdaQuery().eq(TransProvinceRecord::getProvince, transIpRecord.getProv()));
        if (null == provinceRecord) {
            return;
        }
        TransCountryRecord countryRecord = transCountryRecordService.getOne(Wrappers.<TransCountryRecord>lambdaQuery().eq(TransCountryRecord::getCountry, transIpRecord.getCountry()));
        if (null == countryRecord) {
            return;
        }
        TransCityRecord cityRecord = transCityRecordService.getOne(Wrappers.<TransCityRecord>lambdaQuery().eq(TransCityRecord::getCity, transIpRecord.getCity()));
        if (null == cityRecord) {
            return;
        }
        switch (typeEnum) {
            case asr:
                langTopLuaServer.addOrUpdate(typeEnum, transIpRecord.getCode(), provinceRecord.getId().toString(), fromId.toString());
                cityLangTopLuaServer.addOrUpdate(typeEnum, transIpRecord.getCode(), cityRecord.getId().toString(), fromId.toString());
                break;
            case tts:
                langTopLuaServer.addOrUpdate(typeEnum, transIpRecord.getCode(), provinceRecord.getId().toString(), toId.toString());
                cityLangTopLuaServer.addOrUpdate(typeEnum, transIpRecord.getCode(), cityRecord.getId().toString(), toId.toString());
                break;
            case tt:
                String concat = fromId.toString().concat("_").concat(toId.toString());
                langTopLuaServer.addOrUpdate(typeEnum, transIpRecord.getCode(), provinceRecord.getId().toString(), concat);
                cityLangTopLuaServer.addOrUpdate(typeEnum, transIpRecord.getCode(), cityRecord.getId().toString(), concat);
                break;
            default:
                break;
        }
    }

    /**
     * 更新国家排行榜
     */
    public void updateCountryTop(String countryCode, Long cityId, Long provId, int number) {
        if (countryCode.equals("CN")) {
            redisTemplate.opsForZSet().incrementScore(RedisPackagePrefixKey.CITY.concat(countryCode), cityId.toString(), number);
        }
        redisTemplate.opsForZSet().incrementScore(RedisPackagePrefixKey.COUNTRY.concat(countryCode), provId.toString(), number);
    }


    private Object getMaxOnlineUser() {
        Object object = redisTemplate.opsForValue().get(RedisPackagePrefixKey.ONLINE);
        return object == null ? 0 : object;
    }

    //获取全国在线人数
    private List<Map<String, Object>> getOnlineUser(List<TransCountryRecord> list) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(list)) {
            return null;
        }
        Map<String, Object> map;
        for (TransCountryRecord transCountryRecord : list) {
            Long count = luaUtil.countScore(RedisPackagePrefixKey.COUNTRY.concat(transCountryRecord.getCode()));
            map = new HashMap<>();
            map.put("countryCode", transCountryRecord.getCode());
            map.put("country", transCountryRecord.getCountry());
            map.put("score", count);
            map.put("lon", transCountryRecord.getLongitude());
            map.put("lat", transCountryRecord.getLatitude());
            result.add(map);
        }
        return result;
    }


    //获取各省在线人数
    private List<Map<String, Object>> getProvinceOnline(String countryCode, List<TransProvinceRecord> provinceList) {
        List<Map<String, Object>> result = new ArrayList<>();
        Set<ZSetOperations.TypedTuple<Object>> typedTuples = redisTemplate.opsForZSet().rangeWithScores(RedisPackagePrefixKey.COUNTRY.concat(countryCode), 0, -1);
        if (CollectionUtils.isEmpty(typedTuples)) {
            return null;
        }

        typedTuples.forEach(provinceObj -> {
            Map<String, Object> map = new HashMap<>();
            provinceList.forEach(province -> {
                if (Objects.equals(provinceObj.getValue(), province.getId().toString())) {
                    map.put("province", province.getProvince());
                    map.put("score", provinceObj.getScore());
                    map.put("lon", province.getLongitude());
                    map.put("lat", province.getLatitude());
                    map.put("provinceId", province.getId());
                }
            });
            result.add(map);
        });
        return result;
    }

    //获取各国在线人数排行榜
    private List<Map<String, Object>> getOnlineCountryTop(List<TransCountryRecord> list) {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<String, Object> map;
        for (TransCountryRecord transCountryRecord : list) {
            map = new HashMap<>();
            Long count = luaUtil.countScore(RedisPackagePrefixKey.MAX_COUNTRY.concat(transCountryRecord.getCode()));
            map.put("country", transCountryRecord.getCountry());
            map.put("score", count);
            result.add(map);
        }
        result = result.stream().sorted((o1, o2) -> {
            Long score1 = (Long) o1.get("score");
            Long score2 = (Long) o2.get("score");
            return score2.compareTo(score1);
        }).limit(Math.min(result.size(), 10)).collect(Collectors.toList());
        return result;
    }

    //获取各洲/省在线人数排行榜
    private List<HashMap<String, Object>> getOnlineProvinceTop(String countryCode, List<TransProvinceRecord> provinceListByCode) {
        Set<ZSetOperations.TypedTuple<Object>> reverseRange = redisTemplate.opsForZSet().reverseRangeWithScores(RedisPackagePrefixKey.MAX_COUNTRY.concat(countryCode.toUpperCase()), 0, 10);

        if (CollectionUtils.isEmpty(reverseRange)) {
            return null;
        }
        List<HashMap<String, Object>> result = object2List(reverseRange, provinceListByCode).collect(Collectors.toList());
        //如果为空，返回一个默认值
        if (CollectionUtils.isEmpty(result)) {
            if (CollectionUtils.isEmpty(provinceListByCode)) {
                return result;
            }
            HashMap<String, Object> map = new HashMap<>();
            map.put("province", provinceListByCode.get(0).getProvince());
            map.put("score", 0);
            result.add(map);
        }
        return result;
    }

    //将obj转换为省份在线人数列表
    private Stream<HashMap<String, Object>> object2List(Set<ZSetOperations.TypedTuple<Object>> reverseRange, List<TransProvinceRecord> provinceRecords) {
        return reverseRange.stream().map(o -> {
            HashMap<String, Object> map = new HashMap<>();
            provinceRecords.forEach(province -> {
                if (province.getId().equals(Long.parseLong(o.getValue() == null ? "" : o.getValue().toString()))) {
                    map.put("province", province.getProvince());
                }
            });
            map.put("score", o.getScore() == null ? 0 : o.getScore().longValue());
            return map;
        });
    }

    //获取省份语言使用排行榜
    private List<Map<String, String>> getProvinceLangTop(String countryCode, List<TransProvinceRecord> provinceRecords) {
        List<IpLangTopDTO> langTopDTOs = getLangTopDTO(countryCode, provinceRecords);
        if (CollectionUtils.isEmpty(langTopDTOs)) {
            return null;
        }
        Map<String, Integer> collect = langTopDTOs.stream().collect(
                Collectors.groupingBy(this::formatKey, Collectors.summingInt(IpLangTopDTO::getScore)));
        return formatKeyToIpLangDTO(collect);
    }

    private String formatKey(IpLangTopDTO ipLangTopDTO) {
        return ipLangTopDTO.getProvinceName() + "_" + ipLangTopDTO.getFromLangId() + "_" + ipLangTopDTO.getToLangId();
    }

    private List<Map<String, String>> formatKeyToIpLangDTO(Map<String, Integer> map) {
        List<TransLang> transLangs = transLangService.list();
        List<Map<String, String>> result = new ArrayList<>();
        map.keySet().forEach(key -> {
            Map<String, String> langMap = new HashMap<>();
            String[] temp = key.split("_");
            langMap.put("provinceName", temp[0]);
            transLangs.forEach(transLang -> {
                if (transLang.getId().toString().equals(temp[1])) {
                    langMap.put("fromName", transLang.getLangNameZh());
                }
                if (transLang.getId().toString().equals(temp[2])) {
                    langMap.put("toName", transLang.getLangNameZh());
                }
            });
            langMap.put("score", map.get(key).toString());
            result.add(langMap);
        });
        return result.stream().sorted((o1, o2) -> {
            Integer score1 = Integer.parseInt(o1.get("score"));
            Integer score2 = Integer.parseInt(o2.get("score"));
            return score2.compareTo(score1);
        }).limit(Math.min(result.size(), 10)).collect(Collectors.toList());
    }

    //获取城市语言使用排行榜
    private List<Map<String, String>> getCityLangTop(String countryCode, List<TransCityRecord> cityRecordList) {
        List<IpLangTopDTO> langTopDTOs = getCityLangTopDTO(countryCode, cityRecordList);
        if (CollectionUtils.isEmpty(langTopDTOs)) {
            return null;
        }
        Map<String, Integer> collect = langTopDTOs.stream().collect(
                Collectors.groupingBy(this::formatKey, Collectors.summingInt(IpLangTopDTO::getScore)));
        return formatKeyToIpLangDTO(collect);
    }

    /**
     * 获取城市排行榜
     */
    private List<IpLangTopDTO> getCityLangTopDTO(String countryCode, List<TransCityRecord> provinceRecords) {
        Map<Object, Object> countryMap = redisTemplate.opsForHash().entries(RedisPackagePrefixKey.CITY_LANG.concat(WebSocketServerEnum.tt.name()).concat(":").concat(countryCode));
        if (CollectionUtils.isEmpty(countryMap)) {
            return null;
        }
        List<IpLangTopDTO> result = new ArrayList<>();
        //找到每个省的语言使用次数
        provinceRecords.forEach(transCityRecord -> {
            Object o = countryMap.get(transCityRecord.getId().toString());
            if (o == null) {
                return;
            }
            JSONArray langArray = JSONArray.parseArray(o.toString());
            if (!CollectionUtils.isEmpty(langArray)) {
                langArray.forEach(langObj -> {
                    //redis存储数据格式为 [源语言id_目标语言id,分数]
                    IpLangTopDTO langTopDTO = new IpLangTopDTO();
                    //obj转成lang map
                    if (langObj == null) {
                        return;
                    }
                    Map<String, String> langMap = covertLang(langObj, WebSocketServerEnum.tt);
                    if (CollectionUtils.isEmpty(langMap)) {
                        return;
                    }
                    langTopDTO.setFromLangId(langMap.get("fromId"));
                    langTopDTO.setToLangId(langMap.get("toId"));
                    langTopDTO.setScore(Integer.parseInt(langMap.get("score")));
                    langTopDTO.setCountryCode(countryCode);
                    langTopDTO.setCityId(transCityRecord.getId());
                    langTopDTO.setProvinceName(transCityRecord.getCity());
                    result.add(langTopDTO);
                });
            }
        });
        return result;
    }

    /**
     * 获取省份排行榜
     */
    private List<IpLangTopDTO> getLangTopDTO(String countryCode, List<TransProvinceRecord> provinceRecords) {
        Map<Object, Object> countryMap = redisTemplate.opsForHash().entries(RedisPackagePrefixKey.LANG.concat(WebSocketServerEnum.tt.name()).concat(":").concat(countryCode));
        if (CollectionUtils.isEmpty(countryMap)) {
            return null;
        }
        List<IpLangTopDTO> result = new ArrayList<>();
        //找到每个省的语言使用次数
        provinceRecords.forEach(transProvinceRecord -> {
            Object o = countryMap.get(transProvinceRecord.getId().toString());
            if (o == null) {
                return;
            }
            JSONArray langArray = JSONArray.parseArray(o.toString());
            if (!CollectionUtils.isEmpty(langArray)) {
                langArray.forEach(langObj -> {
                    //redis存储数据格式为 [源语言id_目标语言id,分数]
                    IpLangTopDTO langTopDTO = new IpLangTopDTO();
                    //obj转成lang map
                    if (langObj == null) {
                        return;
                    }
                    Map<String, String> langMap = covertLang(langObj, WebSocketServerEnum.tt);
                    if (CollectionUtils.isEmpty(langMap)) {
                        return;
                    }
                    langTopDTO.setFromLangId(langMap.get("fromId"));
                    langTopDTO.setToLangId(langMap.get("toId"));
                    langTopDTO.setScore(Integer.parseInt(langMap.get("score")));
                    langTopDTO.setCountryCode(countryCode);
                    langTopDTO.setProvinceId(transProvinceRecord.getId());
                    langTopDTO.setProvinceName(transProvinceRecord.getProvince());
                    result.add(langTopDTO);
                });
            }
        });
        return result;
    }

    private List<TransStatisticsByDayVO> getProvinceStatistics(Integer provinceId) {
        //获取过去7天在线人数历史数据
        String startDate = DateUtil.getPastDate(7).concat(" 00:00:00");
        String endDate = DateUtil.getPastDate(1).concat(" 23:59:59");
        return transStatisticsService.statisticsProvinceByDay(startDate, endDate, provinceId);
    }


    private void updateOnlineUser() {
        //记录最高在线人数
        Object online = redisTemplate.opsForValue().get(RedisPackagePrefixKey.ONLINE);
        log.info("更新前在线人数:{}", online);
        luaUtil.increaseScore(RedisPackagePrefixKey.ONLINE, 1L);
        online = redisTemplate.opsForValue().get(RedisPackagePrefixKey.ONLINE);
        log.info("更新后在线人数:{}", online);
    }

    /**
     * 定时清空在线人数
     */
    @Scheduled(cron = "58 59 23 * * *")
//    @Scheduled(cron = "0 0/5 * * * ?")
    public void ipOnlineCacheClean() {
        List<TransProvinceRecord> provinces = transProvinceRecordService.list();
        List<TransCityRecord> cities = transCityRecordService.list();
        LocalDateTime now = LocalDateTime.now();
        //遍历每个国家的在线数据
        transCountryRecordService.list().forEach(country -> {
            //转换成数据库存储对象
            List<TransStatistics> transStatistics = getByCountryCode(country);
            //根据省/市id补充数据
            transStatistics.forEach(item -> {
                //中国找到市级
                if (item.getCountryCode().equals("CN")) {
                    cities.forEach(city -> {
                        if (Objects.equals(city.getId(), item.getCityId())) {
                            item.setCity(city.getCity());
                            //根据市的省id获取省名称
                            List<TransProvinceRecord> provinceRecords = provinces.stream().filter(province -> province.getId().equals(city.getProvinceId())).collect(Collectors.toList());
                            if (!CollectionUtils.isEmpty(provinceRecords)) {
                                item.setProvince(provinceRecords.get(0).getProvince());
                                item.setProvinceId(provinceRecords.get(0).getId());
                            }
                        }
                    });
                    //国外只找到省
                } else {
                    provinces.forEach(province -> {
                        if (Objects.equals(province.getId(), item.getProvinceId())) {
                            item.setProvince(province.getProvince());
                        }
                    });
                }
                item.setCreateTime(now);
            });
            transStatisticsService.saveBatch(transStatistics);
            redisTemplate.opsForZSet().removeRange(RedisPackagePrefixKey.MAX_CITY.concat(country.getCode()), 0, -1);
            redisTemplate.opsForZSet().removeRange(RedisPackagePrefixKey.MAX_COUNTRY.concat(country.getCode()), 0, -1);
        });
        redisTemplate.delete(RedisPackagePrefixKey.ONLINE);

        //手动将隔夜在线设备自动上线
        LocalDateTime dateTime = now.plusHours(1);
        Map<String, Session> deviceOnlineMap = sessionComponent.getAllSession();
        log.info("开始同步在线人数:{}", JSONObject.toJSONString(deviceOnlineMap));
        if (deviceOnlineMap.size() <= 0) {
            return;
        }
        for (String s : deviceOnlineMap.keySet()) {
            Session session = deviceOnlineMap.get(s);
            saveByAsync(session.getAttribute("ip"), IpRecordTypeEnum.TRANS, s, false, dateTime, session.id().asLongText());
        }
    }

    /**
     * 封装成历史记录
     */
    private List<TransStatistics> getByCountryCode(TransCountryRecord countryCode) {
        List<TransStatistics> transStatistics = new ArrayList<>();
        //获取省级zset
        Set<ZSetOperations.TypedTuple<Object>> typedTuples = redisTemplate.opsForZSet().rangeWithScores(RedisPackagePrefixKey.MAX_COUNTRY.concat(countryCode.getCode()), 0, -1);
        if (countryCode.getCode().equals("CN")) {
            typedTuples = redisTemplate.opsForZSet().rangeWithScores(RedisPackagePrefixKey.MAX_CITY.concat(countryCode.getCode()), 0, -1);
        }
        if (!CollectionUtils.isEmpty(typedTuples)) {
            typedTuples.forEach(range -> {
                Long value = range.getValue() == null ? null : Long.parseLong(range.getValue().toString());
                Long score = range.getScore() == null ? 0L : new Double(range.getScore().toString()).longValue();
                TransStatistics trans = new TransStatistics();
                trans.setCountry(countryCode.getCountry());
                trans.setCountryCode(countryCode.getCode());
                if (countryCode.getCode().equals("CN")) {
                    trans.setCityId(value);
                } else {
                    trans.setProvinceId(value);
                }
                trans.setScore(score);
                transStatistics.add(trans);
            });
        }
        return transStatistics;
    }

    /**
     * 获取ip记录对象
     */
    private TransIpRecord getIpRecordByIp(String ip, IpRecordTypeEnum typeEnum, String deviceTag) {
        if (ip.trim().contains(",")) {
            ip = ip.trim().split(",")[0];
        }
        TransIpRecord transIpRecord = this.getOne(Wrappers.<TransIpRecord>lambdaQuery()
                .eq(TransIpRecord::getIp, ip)
                .orderByDesc(TransIpRecord::getCreateTime).last("limit 0,1"));
        //如果这个ip在数据库中没有查询到，则调用三方
        if (transIpRecord != null) {
            transIpRecord.setCreateTime(null);
            transIpRecord.setUpdateTime(null);
            transIpRecord.setId(null);
        } else {
            IpAddressResponse ipAddressResponse = IpAddressUtil.ipApi(ip);
            if (Boolean.FALSE.equals(ipAddressResponse.getStatus())) {
                log.info("ip转换地址失败，错误原因为：{}, ip地址为{}", ipAddressResponse.getMsg(), ip);
                return null;
            }
            transIpRecord = new TransIpRecord(ip, typeEnum.getType());
            transIpRecord.setCountry(ipAddressResponse.getCountryName());
            transIpRecord.setCode(ipAddressResponse.getCountryCode());
            transIpRecord.setCity(ipAddressResponse.getCityName());
            transIpRecord.setProv(ipAddressResponse.getProvName());
            transIpRecord.setLat(ipAddressResponse.getLat());
            transIpRecord.setLon(ipAddressResponse.getLon());
        }
        ResponseWrap<Device> device = deviceApi.getDeviceByTag(new GetDeviceByTagDTO(deviceTag));
        if (!device.getCode().equals(200)) {
            log.info("ip地址保存失败,错误原因为:{}, 设备号为：{}，ip地址为:{}", device.getMsg(), deviceTag, ip);
            return null;
        }
        if (null == device.getData()) {
            log.info("ip地址保存失败,错误原因为:{}, 设备号为：{}，ip地址为:{}", "设备信息不存在", deviceTag, ip);
            return null;
        }
        transIpRecord.setDeviceTag(deviceTag);
        transIpRecord.setRegionId(device.getData().getRegionId());
        return transIpRecord;
    }


    /**
     * 获取国家排行榜
     */
    private List<IpLangTopDTO> getCountryLangTop(List<TransCountryRecord> countryRecords) {
        Set<ZSetOperations.TypedTuple<Object>> countryLangTop = redisTemplate.opsForZSet().reverseRangeWithScores(RedisPrefixKey.langTopCountryKey(WebSocketServerEnum.tt), 0, 9);
        if (CollectionUtils.isEmpty(countryLangTop)) {
            return new ArrayList<>();
        }
        List<TransLang> list = transLangService.list();
        List<IpLangTopDTO> result = new ArrayList<>();
        countryLangTop.forEach(countryLang -> {
            Object value = countryLang.getValue();
            if (null == value) {
                return;
            }
            IpLangTopDTO langTopDTO = new IpLangTopDTO();
            JSONObject countryAndLang = JSONObject.parseObject(value.toString());
            if (CollectionUtils.isEmpty(countryAndLang)) {
                return;
            }
            String countryCode = countryAndLang.getString("country");
            String[] langType = countryAndLang.getString("lang").split("_");
            if (CollectionUtils.isEmpty(Arrays.asList(langType))) {
                return;
            }
            list.forEach(transLang -> {
                if (transLang.getId().toString().equals(langType[0])) {
                    langTopDTO.setFromLangName(transLang.getLangNameZh());
                    langTopDTO.setFromLangId(transLang.getId().toString());
                }
                if (langType.length == 2 && transLang.getId().toString().equals(langType[1])) {
                    langTopDTO.setToLangName(transLang.getLangNameZh());
                    langTopDTO.setToLangId(transLang.getId().toString());
                }
            });
            countryRecords.forEach(country -> {
                if (countryCode.equals(country.getCode())) {
                    langTopDTO.setCountryCode(country.getCode());
                    langTopDTO.setCountryName(country.getCountry());
                }
            });
            langTopDTO.setScore(Objects.requireNonNull(countryLang.getScore()).intValue());
            result.add(langTopDTO);
        });
        return result;
    }

    //获取各市在线人数
    private List<Map<String, Object>> getCityOnline(String countryCode, List<TransCityRecord> cityList) {
        List<Map<String, Object>> result = new ArrayList<>();
        Set<ZSetOperations.TypedTuple<Object>> typedTuples = redisTemplate.opsForZSet().rangeWithScores(RedisPackagePrefixKey.CITY.concat(countryCode), 0, -1);
        if (CollectionUtils.isEmpty(typedTuples)) {
            return null;
        }

        typedTuples.forEach(cityObj -> {
            Map<String, Object> map = new HashMap<>();
            cityList.forEach(city -> {
                if (Objects.equals(cityObj.getValue(), city.getId().toString())) {
                    map.put("city", city.getCity());
                    map.put("score", cityObj.getScore());
                    map.put("lon", city.getLongitude());
                    map.put("lat", city.getLatitude());
                    result.add(map);
                }
            });
        });
        return result;
    }

    //获取各洲/省在线人数排行榜
    private List<HashMap<String, Object>> getOnlineCityTop(String countryCode, List<TransCityRecord> cityRecordList) {
        Set<ZSetOperations.TypedTuple<Object>> reverseRange = redisTemplate.opsForZSet().reverseRangeWithScores(RedisPackagePrefixKey.MAX_CITY.concat(countryCode.toUpperCase()), 0, -1);
        if (CollectionUtils.isEmpty(reverseRange)) {
            return null;
        }
        log.info("市级在线人数redis值:{}", JSONObject.toJSONString(reverseRange));
        List<HashMap<String, Object>> result = object2CityList(reverseRange, cityRecordList).collect(Collectors.toList());
        log.info("转换后结果集:{}", JSONObject.toJSONString(result));
        //如果为空，返回一个默认值
        if (CollectionUtils.isEmpty(result)) {
            if (CollectionUtils.isEmpty(cityRecordList)) {
                return result;
            }
            HashMap<String, Object> map = new HashMap<>();
            map.put("city", cityRecordList.get(0).getCity());
            map.put("score", 0);
            result.add(map);
        }
        if (result.size() > 10) {
            result = result.subList(0, 10);
        }
        return result;
    }

    //将obj转换为城市在线人数列表
    private Stream<HashMap<String, Object>> object2CityList(Set<ZSetOperations.TypedTuple<Object>> reverseRange, List<TransCityRecord> cityRecordList) {
        return reverseRange.stream().map(o -> {
            HashMap<String, Object> map = new HashMap<>();
            cityRecordList.forEach(cityRecord -> {
                if (cityRecord.getId().equals(Long.parseLong(o.getValue() == null ? "" : o.getValue().toString()))) {
                    map.put("city", cityRecord.getCity());
                    map.put("score", o.getScore() == null ? 0 : o.getScore().longValue());
                }
            });
            return map;
        }).filter(map -> !CollectionUtils.isEmpty(map));
    }

    @Scheduled(cron = "58 59 23 * * *")
//    @Scheduled(cron = "0 0/5 * * * ?")
    public void cleanLangTop() {
        LocalDateTime now = LocalDateTime.now();
        //考虑到有些设备不会同一天上下线，所以不选择使用ip记录表
//        List<TransIpRecord> list = this.list(Wrappers.<TransIpRecord>lambdaQuery()
//                .between(TransIpRecord::getCreateTime, startTime, endTime).groupBy(TransIpRecord::getCode));
        List<TransCountryRecord> list = transCountryRecordService.list();
        if (CollectionUtils.isEmpty(list)) {
            return;
        }
        WebSocketServerEnum[] transTypeEnums = WebSocketServerEnum.values();
        for (WebSocketServerEnum transTypeEnum : transTypeEnums) {
            coverLangStatistics(transTypeEnum, list, now);
        }
    }

    private void coverLangStatistics(WebSocketServerEnum typeEnum, List<TransCountryRecord> list, LocalDateTime now) {
        //省级排行榜key
        List<String> codeKey = list.stream()
                .map(item -> RedisPrefixKey.langTopTypeKey(typeEnum, item.getCode()))
                .collect(Collectors.toList());
        List<String> cityKey = list.stream()
                .map(item -> RedisPrefixKey.cityLangTopTypeKey(typeEnum, item.getCode()))
                .collect(Collectors.toList());
        List<TransLangStatistics> result = new ArrayList<>();
        list.forEach(transCountryRecord -> {
            if (null == transCountryRecord) {
                return;
            }
            List<TransProvinceRecord> provinceRecordList = transProvinceRecordService.list(Wrappers.<TransProvinceRecord>lambdaQuery().eq(TransProvinceRecord::getCountryId, transCountryRecord.getId()));
            provinceRecordList.forEach(transProvinceRecord -> {

                Object langTypeAndScores;
                //中国额外获取市级
                if (transCountryRecord.getCode().equals("CN")) {
                    List<TransCityRecord> transCityRecords = transCityRecordService.list(Wrappers.<TransCityRecord>lambdaQuery().eq(TransCityRecord::getProvinceId, transProvinceRecord.getId()));
                    if (CollectionUtils.isEmpty(transCityRecords)) {
                        return;
                    }
                    transCityRecords.forEach(transCity -> {
                        Object cityLangTopRedis = redisTemplate.opsForHash().get(RedisPrefixKey.cityLangTopTypeKey(typeEnum, transCountryRecord.getCode()), transCity.getId().toString());
                        List<TransLangStatistics> transLangStatistics = getTransLangStatistics(cityLangTopRedis, transProvinceRecord, typeEnum, transCountryRecord, now, transCity);
                        if (CollectionUtils.isEmpty(transLangStatistics)) {
                            return;
                        }
                        result.addAll(transLangStatistics);
                    });
                    return;
                } else {
                    langTypeAndScores = redisTemplate.opsForHash().get(RedisPrefixKey.langTopTypeKey(typeEnum, transCountryRecord.getCode()), transProvinceRecord.getId().toString());
                }
                List<TransLangStatistics> transLangStatistics = getTransLangStatistics(langTypeAndScores, transProvinceRecord, typeEnum, transCountryRecord, now, null);
                if (!CollectionUtils.isEmpty(transLangStatistics)) {
                    result.addAll(transLangStatistics);
                }

            });
        });
        redisTemplate.delete(codeKey);
        redisTemplate.delete(cityKey);
        redisTemplate.opsForZSet().removeRange(RedisPrefixKey.langTopCountryKey(typeEnum), 0, -1);
        transLangStatisticsService.saveBatch(result);
    }

    private List<TransLangStatistics> getTransLangStatistics(Object redisObj, TransProvinceRecord transProvinceRecord, WebSocketServerEnum typeEnum, TransCountryRecord transCountryRecord, LocalDateTime now, TransCityRecord transCityRecord) {
        if (null == redisObj) {
            return null;
        }
        List<TransLangStatistics> result = new ArrayList<>();
        JSONArray array = JSONObject.parseArray(redisObj.toString());
        array.forEach(langTypeAndScore -> {
            Map<String, String> langMap = covertLang(langTypeAndScore, typeEnum);
            if (CollectionUtils.isEmpty(langMap)) {
                return;
            }
            TransLangStatistics transLangStatistics = new TransLangStatistics();
            transLangStatistics.setCountry(transCountryRecord.getCountry());
            transLangStatistics.setCountryCode(transCountryRecord.getCode());
            transLangStatistics.setProvince(transProvinceRecord.getProvince());
            transLangStatistics.setProvinceId(transProvinceRecord.getId());
            transLangStatistics.setToId(StringUtils.isEmpty(langMap.get("toId")) ? null : Long.parseLong(langMap.get("toId")));
            transLangStatistics.setFromId(StringUtils.isEmpty(langMap.get("fromId")) ? null : Long.parseLong(langMap.get("fromId")));
            transLangStatistics.setScore(Long.parseLong(langMap.get("score")));
            transLangStatistics.setCreateTime(now);
            if (null != transCityRecord) {
                transLangStatistics.setCity(transCityRecord.getCity());
                transLangStatistics.setCityId(transCityRecord.getId());
            }
            result.add(transLangStatistics);
        });
        return result;
    }

    private Map<String, String> covertLang(Object o, WebSocketServerEnum typeEnum) {
        Map<String, String> result = new HashMap<>();
        //redis存储数据格式为 [源语言id_目标语言id,分数]
        JSONArray lang = JSONObject.parseArray(o.toString());
        String langType = lang.getString(0);
        if (StringUtils.isEmpty(langType)) {
            return null;
        }
        String[] types = langType.split("_");
        switch (typeEnum) {
            case tt:
                result.put("fromId", types[0]);
                result.put("toId", types[1]);
                break;
            case asr:
                result.put("fromId", types[0]);
                break;
            case tts:
                result.put("toId", types[0]);
        }
        result.put("score", lang.getString(1));
        return result;
    }

}
