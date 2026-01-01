package cn.acheng1314.device.factory;

import cn.acheng1314.device.factory.impl.AsrDeviceCloudFileServiceImpl;
import cn.acheng1314.device.factory.impl.AtsDeviceCloudFileServiceImpl;
import cn.acheng1314.device.factory.impl.StnDeviceCloudFileServiceImpl;
import cn.acheng1314.device.factory.impl.TransRecordDeviceCloudFileServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class DeviceCloudFileFactory {

    private final Map<String, DeviceCloudFileFactoryService> map = new HashMap<>();
    @Autowired
    private StnDeviceCloudFileServiceImpl stnDeviceCloudFileService;
    @Autowired
    private AtsDeviceCloudFileServiceImpl atsDeviceCloudFileService;
    @Autowired
    private TransRecordDeviceCloudFileServiceImpl transRecordDeviceCloudFileService;
    @Autowired
    private AsrDeviceCloudFileServiceImpl asrDeviceCloudFileService;


    @PostConstruct
    private void init() {
        map.put("STN", stnDeviceCloudFileService);
        map.put("ASR", asrDeviceCloudFileService);
        map.put("TRANS_RECORD", transRecordDeviceCloudFileService);
        map.put("ATS", atsDeviceCloudFileService);
    }

    public DeviceCloudFileFactoryService getService(String systemCode) {
        return map.get(systemCode);
    }
}
