package cn.acheng1314.device.service.impl;

import acheng1314.cn.exceptions.BusinessException;
import acheng1314.cn.exceptions.ValidFailedException;
import acheng1314.cn.model.ResponseWrap;
import cn.acheng1314.data.utils.RedisUtil;
import cn.acheng1314.device.config.ScreenH5Config;
import cn.acheng1314.device.constant.MatchRedisKeyConstant;
import cn.acheng1314.device.dto.BianJianDeviceResourceDTO;
import cn.acheng1314.device.dto.DevicesMatchPairDTO;
import cn.acheng1314.device.dto.GetDeviceByTagDTO;
import cn.acheng1314.device.entity.Device;
import cn.acheng1314.device.entity.DeviceImRegister;
import cn.acheng1314.device.entity.DeviceMatch;
import cn.acheng1314.device.enums.DeviceEnum;
import cn.acheng1314.device.feign.RemoteDeviceApi;
import cn.acheng1314.device.mapper.DeviceMatchMapper;
import cn.acheng1314.device.service.IDeviceImRegisterService;
import cn.acheng1314.device.service.IDevicesMatchService;
import cn.acheng1314.device.service.IMService;
import cn.acheng1314.device.vo.DeviceMatchVO;
import cn.acheng1314.device.vo.ImResponse;
import cn.acheng1314.device.vo.ImResponseInfo;
import cn.acheng1314.multimedia.dto.DeviceResourceDTO;
import cn.acheng1314.multimedia.feign.RemoteDeviceResourceApi;
import cn.acheng1314.multimedia.model.DeviceResource;
import cn.acheng1314.trans.enums.ResponseStatusEnum;
import cn.acheng1314.trans.feign.RemoteRefreshScreenApi;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.CollectionUtils;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class DevicesMatchServiceImpl extends ServiceImpl<DeviceMatchMapper, DeviceMatch> implements IDevicesMatchService {

    @Autowired
    private RedisUtil redisTemplate;

    @Autowired
    private DeviceMatchMapper yunjiDeviceMatchMapper;

    @Autowired
    private IDeviceImRegisterService deviceImRegisterService;

    @Autowired
    private IMService imServiceImpl;

    @Autowired
    private RemoteDeviceResourceApi remoteDeviceResourceApi;

    @Autowired
    private RemoteDeviceApi remoteDeviceApi;

    @Autowired
    private RemoteRefreshScreenApi remoteRefreshScreenApi;

    @Autowired
    private ScreenH5Config screenH5Config;

    private static ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();


    /**
     * 用于投屏码轮流交换
     * 每隔一天，后继交换成前驱投屏码
     */
    @PostConstruct
    public void screenRandomSchedule(){
        scheduledExecutorService.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                List<DeviceMatch> deviceMatches = yunjiDeviceMatchMapper.selectList(Wrappers.<DeviceMatch>lambdaQuery()
                                .isNotNull(DeviceMatch::getScreenRandom)
                        .orderByAsc(DeviceMatch::getCreateTime));
                if(ObjectUtils.isEmpty(deviceMatches)){
                    return;
                }
                if(deviceMatches.size()==1){
                    deviceMatches.get(0).setScreenRandom(getScreenRandom());
                    yunjiDeviceMatchMapper.updateById(deviceMatches.get(0));
                    return;
                }
                String lastScreenCode= deviceMatches.get(deviceMatches.size()-1).getScreenRandom();
                for (int i = 0; i < deviceMatches.size(); i++) {
                    if(i==deviceMatches.size()-1){
                        deviceMatches.get(0).setScreenRandom(lastScreenCode);
                        yunjiDeviceMatchMapper.updateById(deviceMatches.get(0));
                    }else {
                        deviceMatches.get(i+1).setScreenRandom(deviceMatches.get(i).getScreenRandom());
                        yunjiDeviceMatchMapper.updateById(deviceMatches.get(i+1));
                    }
                }
            }
        },0,1, TimeUnit.DAYS);
    }

//    /**
//     * 获取设备配对码
//     *
//     * @param deviceId
//     * @return
//     */
//    @Override
//    public synchronized String getMatchPairCode(String deviceId) throws ValidFailedException {
//
//        if (StringUtils.isEmpty(deviceId)) {
//            throw new ValidFailedException(DeviceEnum.DEVICE_ID_EMPTY.getMessage());
//        }
//        String deviceCode = (String) redisTemplate.opsForValue().get("code_" + deviceId);
//
//        if (StringUtils.isEmpty(deviceCode)) {
//
//            //成唯一随机码与本机deviceId对应,保存，3分钟生效
//            while (hander) {
//                Random random = new Random();
//
//                Integer code = random.nextInt(10000);
//
//                String strCode = new DecimalFormat("0000").format(code);
//
//                String deviceImei = (String) redisTemplate.opsForValue().get(strCode);
//                if (deviceImei == null) {
//                    deviceCode = strCode;
//                    redisTemplate.opsForValue().set("code_" + deviceId, strCode, 3, TimeUnit.MINUTES);
//                    redisTemplate.opsForValue().set(strCode, deviceId, 3, TimeUnit.MINUTES);
//
//                    hander = false;
//                }
//
//            }
//
//        } else {
//            //重新获取到的码时间重置
//            redisTemplate.opsForValue().set("code_" + deviceId, deviceCode, 3, TimeUnit.MINUTES);
//            redisTemplate.opsForValue().set(deviceCode, deviceId, 3, TimeUnit.MINUTES);
//        }
//
//        hander = true;
//
//        return deviceCode;
//    }

    @Override
    public synchronized String getMatchPairCode(String deviceId) throws ValidFailedException {

        if (StringUtils.isEmpty(deviceId)) {
            throw new ValidFailedException(DeviceEnum.DEVICE_ID_EMPTY.getMessage());
        }

        //获取使用中的码
        Object pairsUsed = redisTemplate.get(MatchRedisKeyConstant.MATCH_PAIR_CODE_USED);
        List<DevicesMatchPairDTO> used;
        if (pairsUsed != null) {
            used = JSONObject.parseArray(JSONObject.toJSONString(pairsUsed), DevicesMatchPairDTO.class);
        } else {
            used = new ArrayList<>();
        }

        DevicesMatchPairDTO matchPairByUsedPairs = getMatchPairByUsedPairs(pairsUsed, null, deviceId);
        if (null != matchPairByUsedPairs) {
            used.remove(matchPairByUsedPairs);
        }

        //从预生成的未使用配对码中获取
        Object unused = redisTemplate.get(MatchRedisKeyConstant.MATCH_PAIR_CODE_UNUSED);
        List<String> unusedPairs = null;
        if (null != unused) {
            unusedPairs = JSONObject.parseArray(JSONObject.toJSONString(unused), String.class);
        }

        //若池中无数据，立即生成10个
        if (CollectionUtils.isEmpty(unusedPairs)) {
            unusedPairs = createMatchPairs();
        }

        //如果配对码池中数量小于3个，异步生成10个码
        if (CollectionUtils.isNotEmpty(unusedPairs) && unusedPairs.size() < 5) {
            new Thread(this::createMatchPairs).start();
        }
        String deviceCode = unusedPairs.get(0);
        unusedPairs.remove(deviceCode);

        matchPairByUsedPairs = new DevicesMatchPairDTO();
        matchPairByUsedPairs.setDeviceId(deviceId);
        matchPairByUsedPairs.setCreatTime(System.currentTimeMillis());
        matchPairByUsedPairs.setCode(deviceCode);
        used.add(matchPairByUsedPairs);
        redisTemplate.set(MatchRedisKeyConstant.MATCH_PAIR_CODE_USED, used);
        redisTemplate.set(MatchRedisKeyConstant.MATCH_PAIR_CODE_UNUSED, unusedPairs);
        return deviceCode;
    }

    /**
     * 批量生成未使用配对码
     */
    private LinkedList<String> createMatchPairs() {
        Random random = new Random();
        String strCode;
        LinkedList<String> pairs = new LinkedList<>();
        DevicesMatchPairDTO matchPairByUsedPairs;
        for (; 20 > pairs.size(); ) {
            strCode = new DecimalFormat("0000").format(random.nextInt(10000));
            matchPairByUsedPairs = getMatchPairByUsedPairs(redisTemplate.get(MatchRedisKeyConstant.MATCH_PAIR_CODE_USED), strCode, "");
            if (matchPairByUsedPairs == null) {
                pairs.add(strCode);
                continue;
            }
        }
        redisTemplate.set(MatchRedisKeyConstant.MATCH_PAIR_CODE_UNUSED, pairs);
        return pairs;
    }

    /**
     * 根据code或者设备号获取配对对象
     *
     * @param pairs
     * @param code
     * @param deviceId
     * @return
     */
    private DevicesMatchPairDTO getMatchPairByUsedPairs(Object pairs, String code, String deviceId) {
        if (null == pairs) {
            return null;
        }
        List<DevicesMatchPairDTO> devicesMatchPairDTOS = JSONObject.parseArray(JSONObject.toJSONString(pairs), DevicesMatchPairDTO.class);
        if (CollectionUtils.isEmpty(devicesMatchPairDTOS)) {
            return null;
        }
        //根据code匹配
        if (StringUtils.isNotBlank(code)) {
            devicesMatchPairDTOS = devicesMatchPairDTOS.stream()
                    .filter(a -> a.getCode().equals(code))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(devicesMatchPairDTOS)) {
                return null;
            }
        }
        //根据设备和匹配
        if (StringUtils.isNotBlank(deviceId)) {
            devicesMatchPairDTOS = devicesMatchPairDTOS.stream()
                    .filter(a -> a.getDeviceId().equals(deviceId))
                    .collect(Collectors.toList());
            if (CollectionUtils.isEmpty(devicesMatchPairDTOS)) {
                return null;
            }
        }
        return devicesMatchPairDTOS.get(0);
    }

    /**
     * 匹配配对码
     *
     * @param deviceId
     * @param localCode
     * @param pairCode
     * @return
     */
    @Override
    public String matchPair(String deviceId, String localCode, String pairCode) throws ValidFailedException {

        if (StringUtils.isEmpty(deviceId)) {
            throw new ValidFailedException(DeviceEnum.DEVICE_ID_EMPTY.getMessage());
        }
        if (StringUtils.isEmpty(pairCode) || StringUtils.isEmpty(localCode)) {
            throw new ValidFailedException(DeviceEnum.PAIR_CODE_EMPTY.getMessage());
        }

        Object o = redisTemplate.get(MatchRedisKeyConstant.MATCH_PAIR_CODE_USED);

        DevicesMatchPairDTO pairCodeDto = getMatchPairByUsedPairs(o, pairCode, null);
        DevicesMatchPairDTO localCodeDto = getMatchPairByUsedPairs(o, localCode, null);


        if (null == pairCodeDto || null == localCodeDto) {
            throw new ValidFailedException(DeviceEnum.PAIR_CODE_NOT_EXISTS.getMessage());
        }
        long now = System.currentTimeMillis();
        //现在时间减去创建时间大于3分钟则超时
        if (now - pairCodeDto.getCreatTime() > 1000 * 60 * 3 || now - localCodeDto.getCreatTime() > 1000 * 60 * 3) {
            throw new ValidFailedException(DeviceEnum.PAIR_CODE_NOT_EXISTS.getMessage());
        }
        String deviceImei = pairCodeDto.getDeviceId();
        String localDevice = localCodeDto.getDeviceId();
        if (StringUtils.isEmpty(deviceImei) || StringUtils.isBlank(localDevice)) {
            throw new ValidFailedException(DeviceEnum.PAIR_CODE_NOT_EXISTS.getMessage());
        }
        if (deviceId.equals(deviceImei) || StringUtils.isBlank(localDevice)) {
            throw new ValidFailedException(DeviceEnum.DEVICE_CODE_ERROR.getMessage());
        }


        //保存到数据库中进行配对保存(待考虑，配对成功后，前端再调用后端进行保存配对信息)
        //也可以先保存再进行状态修改
        return deviceImei;
    }

    /**
     * 确认配对
     *
     * @param deviceId
     * @param localCode
     * @param pairDeviceId
     * @param pairCode
     * @return
     */
    @Override
    public synchronized boolean confirmPair(String deviceId, String localCode, String pairDeviceId, String pairCode) throws Exception {

        DeviceMatch match = new DeviceMatch();
        match.setDeviceIdMaster(pairDeviceId);
        match.setDeviceIdSlave(deviceId);
        match.setMasterRandom(localCode);
        match.setSlaveRandom(pairCode);

        //查询一次,需改造sql
        List<DeviceMatch> yunjiDeviceMatches = yunjiDeviceMatchMapper.selectList(Wrappers.<DeviceMatch>lambdaQuery()
                .or().eq(DeviceMatch::getDeviceIdMaster, deviceId)
                .or().eq(DeviceMatch::getDeviceIdSlave, deviceId)
                .or().eq(DeviceMatch::getDeviceIdMaster, pairDeviceId)
                .or().eq(DeviceMatch::getDeviceIdSlave, pairDeviceId));
        if (CollectionUtils.isEmpty(yunjiDeviceMatches)) {

            //清除redis缓存
            Object pairs = redisTemplate.get(MatchRedisKeyConstant.MATCH_PAIR_CODE_USED);
            DevicesMatchPairDTO pairCodeMatch = getMatchPairByUsedPairs(pairs, pairCode, "");
            DevicesMatchPairDTO localCodeMatch = getMatchPairByUsedPairs(pairs, localCode, "");
            List<DevicesMatchPairDTO> devicesMatchPairDTOS = JSONObject.parseArray(JSONObject.toJSONString(pairs), DevicesMatchPairDTO.class);
            if (pairCodeMatch != null && localCodeMatch != null) {
                //设置屏幕码
                match.setScreenRandom(getScreenRandom());
                //保存到数据库,确定配对关系
                if (!this.save(match)) {
                    throw new Exception("配对设备失败，请检查!");
                }
                devicesMatchPairDTOS.remove(pairCodeMatch);
                devicesMatchPairDTOS.remove(localCodeMatch);
                redisTemplate.set(MatchRedisKeyConstant.MATCH_PAIR_CODE_USED, devicesMatchPairDTOS);
            } else {
                throw new ValidFailedException(DeviceEnum.PAIR_CODE_NOT_EXISTS.getMessage());
            }
            return true;
        } else {
            log.info("设备已配还没有解除绑定");
            throw new ValidFailedException(DeviceEnum.PAIR_IS_BINDING.getMessage());
        }


    }

    @Override
    public boolean deviceRoleSwap(String masterDevice, String slaveDevice) {
        List<DeviceMatch> yunjiDeviceMatches = yunjiDeviceMatchMapper.selectList(Wrappers.<DeviceMatch>lambdaQuery()
                .or().eq(DeviceMatch::getDeviceIdMaster, masterDevice)
                .or().eq(DeviceMatch::getDeviceIdSlave, masterDevice)
                .or().eq(DeviceMatch::getDeviceIdMaster, slaveDevice)
                .or().eq(DeviceMatch::getDeviceIdSlave, slaveDevice));
        if (CollectionUtils.isEmpty(yunjiDeviceMatches)) {
            throw new ValidFailedException(DeviceEnum.DEVICE_NOT_FIND.getMessage());
        }

        if (yunjiDeviceMatches.size() > 1) {
            log.error("交换角色找到多条配对记录, master：{}, slave：{}", masterDevice, slaveDevice);
            throw new BusinessException(ResponseStatusEnum.SERVER_ERROR.getMessage());
        }

        DeviceMatch deviceMatch = yunjiDeviceMatches.get(0);
        String master=deviceMatch.getDeviceIdMaster();
        deviceMatch.setDeviceIdMaster(masterDevice);
        deviceMatch.setDeviceIdSlave(slaveDevice);
        String masterRandom = deviceMatch.getMasterRandom();
        deviceMatch.setMasterRandom(deviceMatch.getSlaveRandom());
        deviceMatch.setSlaveRandom(masterRandom);
        deviceMatch.setScreenRandom(getScreenRandom());
        int i = yunjiDeviceMatchMapper.updateById(deviceMatch);
        if(i==1){
            //刷新投屏码
            remoteRefreshScreenApi.refreshScreen(master);
            return true;
        }
        return false;
    }

    /**
     * 获取配对设备，及设备的im号
     *
     * @param deviceId
     * @return
     */
    @Override
    @Transactional
    public ImResponseInfo getMatchPairDevice(String deviceId) throws ValidFailedException {

        if (StringUtils.isBlank(deviceId)) {
            throw new ValidFailedException("设备号不能为空");
        }

//        DeviceImRegister imAccid = deviceImRegisterService.getOne(Wrappers.<DeviceImRegister>lambdaQuery()
//                .eq(StringUtils.isNotBlank(deviceId), DeviceImRegister::getDeviceId, deviceId));
//        ImResponse imPo = new ImResponse();
//
//        //创建IM账号
//        if (imAccid == null) {
//            imPo = imServiceImpl.registerImUser(deviceId);
//            DeviceImRegister record = new DeviceImRegister();
//            record.setDeviceId(deviceId);
//
//            //如果注册失败，则去刷新TOKEN
//            switch (imPo.getCode()) {
//                case 200:
//                    record.setAccId(imPo.getInfo().getAccid());
//                    record.setToken(imPo.getInfo().getToken());
//                    deviceImRegisterService.save(record);
//                    break;
//                case 414:
//                    imPo = imServiceImpl.refreshToken(deviceId);
//                    if (imPo.getCode() == 200) {
//                        record.setAccId(imPo.getInfo().getAccid());
//                        record.setToken(imPo.getInfo().getToken());
//                        deviceImRegisterService.remove(Wrappers.<DeviceImRegister>lambdaQuery().eq(DeviceImRegister::getDeviceId, deviceId));
//                        deviceImRegisterService.save(record);
//                    }
//                    break;
//                default:
//                    throw new ValidFailedException(imPo.getDesc());
//            }
//
//        } else {
//            imPo.getInfo().setAccid(imAccid.getAccId());
//            imPo.getInfo().setToken(imAccid.getToken());
//        }

        ImResponseInfo imResponseInfo = new ImResponseInfo();
        imResponseInfo.setAccid(deviceId);

        //获取我的配对机器
        DeviceMatch localOne = this.getOne(Wrappers.<DeviceMatch>lambdaQuery()
                .eq(DeviceMatch::getDeviceIdMaster, deviceId)
                .or().eq(DeviceMatch::getDeviceIdSlave, deviceId));
        if (localOne != null) {
            imResponseInfo.setScreenCode(localOne.getScreenRandom());
            imResponseInfo.setScreenUrl(screenH5Config.getUrl()+"?screenCode="+localOne.getScreenRandom()+"&"+"imei="+localOne.getScreenRandom());
            if (localOne.getDeviceIdMaster().equals(deviceId)) {
                imResponseInfo.setMatchDeviceId(localOne.getDeviceIdSlave());
            }
            if (localOne.getDeviceIdSlave().equals(deviceId)) {
                imResponseInfo.setMatchDeviceId(localOne.getDeviceIdMaster());
            }
        } else {
            imResponseInfo.setMatchDeviceId("");
        }

        return imResponseInfo;
    }

    @Override
    public DeviceMatchVO getMatchDeviceByScreenCode(String screenCode) {
        DeviceMatch one = this.getOne(Wrappers.<DeviceMatch>lambdaQuery().eq(DeviceMatch::getScreenRandom, screenCode));
        if(one==null){
            return null;
        }
        return DeviceMatchVO.builder()
                .deviceMaster(one.getDeviceIdMaster())
                .deviceSlave(one.getDeviceIdSlave())
                .masterRandom(one.getMasterRandom())
                .slaveRandom(one.getSlaveRandom())
                .build();
    }

    @Override
    public ImResponse.Info getImInfo(String deviceId) throws ValidFailedException {
        if (StringUtils.isBlank(deviceId)) {
            throw new ValidFailedException("设备号不能为空");
        }

        DeviceImRegister imAccid = deviceImRegisterService.getOne(Wrappers.<DeviceImRegister>lambdaQuery()
                .eq(StringUtils.isNotBlank(deviceId), DeviceImRegister::getDeviceId, deviceId));
        ImResponse imPo = new ImResponse();

        //创建IM账号
        if (imAccid == null) {
            imPo = imServiceImpl.registerImUser(deviceId);
            DeviceImRegister record = new DeviceImRegister();
            record.setDeviceId(deviceId);

            //如果注册失败，则去刷新TOKEN
            switch (imPo.getCode()) {
                case 200:
                    record.setAccId(imPo.getInfo().getAccid());
                    record.setToken(imPo.getInfo().getToken());
                    deviceImRegisterService.save(record);
                    break;
                case 414:
                    imPo = imServiceImpl.refreshToken(deviceId);
                    if (imPo.getCode() == 200) {
                        record.setAccId(imPo.getInfo().getAccid());
                        record.setToken(imPo.getInfo().getToken());
                        deviceImRegisterService.remove(Wrappers.<DeviceImRegister>lambdaQuery().eq(DeviceImRegister::getDeviceId, deviceId));
                        deviceImRegisterService.save(record);
                    }
                    break;
                default:
                    throw new ValidFailedException(imPo.getDesc());
            }

        } else {
            imPo.getInfo().setAccid(imAccid.getAccId());
            imPo.getInfo().setToken(imAccid.getToken());
        }

        return imPo.getInfo();
    }

    @Override
    public ImResponse.Info refreshImInfo(String deviceId) throws ValidFailedException {
        deviceImRegisterService.remove(Wrappers.<DeviceImRegister>lambdaQuery()
                .eq(StringUtils.isNotBlank(deviceId), DeviceImRegister::getDeviceId, deviceId));
        return getImInfo(deviceId);
    }

    @Override
    public DeviceMatchVO getMatchDeviceByDeviceId(String deviceId) {
        if (StringUtils.isBlank(deviceId)) {
            throw new ValidFailedException("设备号为空");
        }
        //获取我的配对机器
        DeviceMatch localOne = this.getOne(Wrappers.<DeviceMatch>lambdaQuery()
                .eq(DeviceMatch::getDeviceIdMaster, deviceId)
                .or().eq(DeviceMatch::getDeviceIdSlave, deviceId));
        if (localOne == null) {
            return null;
        }
        return DeviceMatchVO.builder()
                .deviceSlave(localOne.getDeviceIdSlave())
                .deviceMaster(localOne.getDeviceIdMaster())
                .slaveRandom(localOne.getSlaveRandom())
                .masterRandom(localOne.getMasterRandom())
                .build();
    }

    /**
     * 解绑配对
     *
     * @param deviceId
     * @return
     */
    @Override
    public boolean unBindingPair(String deviceId) throws ValidFailedException {
        if (StringUtils.isBlank(deviceId)) {
            throw new ValidFailedException("设备不能为空");
        }

        //删除数据库的配对信息
        DeviceMatch localOne = yunjiDeviceMatchMapper.selectOne(Wrappers.<DeviceMatch>lambdaQuery()
                .eq(DeviceMatch::getDeviceIdMaster, deviceId)
                .or().eq(DeviceMatch::getDeviceIdSlave, deviceId));
        if (localOne != null) {
            //刷新投屏码
            remoteRefreshScreenApi.refreshScreen(localOne.getDeviceIdMaster());
            return this.removeById(localOne.getId());
        }
        return true;
    }

    @Override
    public boolean refreshScreenContent(String deviceId) {
        if (StringUtils.isBlank(deviceId)) {
            throw new ValidFailedException("设备不能为空");
        }
        DeviceMatch localOne = yunjiDeviceMatchMapper.selectOne(Wrappers.<DeviceMatch>lambdaQuery()
                .eq(DeviceMatch::getDeviceIdMaster, deviceId)
                .or().eq(DeviceMatch::getDeviceIdSlave, deviceId));
        if (localOne != null) {
            remoteRefreshScreenApi.refreshContent(localOne.getDeviceIdMaster());
            return true;
        }
        return false;
    }

    @SneakyThrows
    @Override
    public ResponseWrap<List<DeviceResource>> getResourceList(BianJianDeviceResourceDTO bianJianDeviceResourceDTO) {
        GetDeviceByTagDTO getDeviceByTagDTO = new GetDeviceByTagDTO(bianJianDeviceResourceDTO.getDeviceId());
        Device data = remoteDeviceApi.getDeviceByTag(getDeviceByTagDTO).getData();
        if (null == data) {
            return ResponseWrap.<List<DeviceResource>>instance().initHttpCode(HttpStatus.BAD_REQUEST, "设备号不存在");
        }
        DeviceResourceDTO deviceResourceDTO = new DeviceResourceDTO();
        deviceResourceDTO.setRegionId(data.getRegionId().toString());
        deviceResourceDTO.setType(bianJianDeviceResourceDTO.getType());
        return remoteDeviceResourceApi.list(deviceResourceDTO);
    }

    /**
     * 获取投屏码
     * @return
     */
    public synchronized String getScreenRandom(){
        String random;
        for (;;){
            //todo 为了防止线程轮转时投屏码已经使用了所以这里实时查询库
            List<DeviceMatch> deviceMatches = yunjiDeviceMatchMapper.selectList(Wrappers.<DeviceMatch>lambdaQuery().isNotNull(DeviceMatch::getScreenRandom));
            Random r=new Random();
            random = new DecimalFormat("000000").format(r.nextInt(1000000));
            if(ObjectUtils.isEmpty(deviceMatches)){
                return random;
            }else{
                String finalRandom = random;
                if(deviceMatches.stream().anyMatch(match -> match.getScreenRandom().equals(finalRandom))){
                    continue;
                }
                return random;
            }
        }
    }

//    public static void main(String[] args) {
//        Random random = new Random();
//        for (int i = 0; i < 100; i++) {
//            String format = new DecimalFormat("000000").format(random.nextInt(1000000));
//            System.out.println(format);
//        }
//    }

//    public static void main(String[] args) {
//        Random r = new Random(1);
//        for (int i = 0; i < 5; i++) {
//            int ran1 = r.nextInt(10000);
//            System.out.println(ran1);
//            String str = new DecimalFormat("0000").format(ran1);
//            System.out.println(str);
//        }
//        Random r2 = new Random();
//        for (int i = 0; i < 5; i++) {
//            int ran1 = r2.nextInt(10000);
//
//            System.out.println(ran1);
//        }
//        int max = 10000, min = 1;
//        int ran2 = (int) (Math.random() * (max - min) + min);
//        System.out.println(ran2);
//
//
//    }


}
	
	


