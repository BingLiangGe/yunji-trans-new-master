package cn.acheng1314.trans.websoket.v5.binary;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.enums.ActionEnum;
import cn.acheng1314.trans.websoket.v5.binary.impl.AsrDoingBinaryBusinessServiceImpl;
import cn.acheng1314.trans.websoket.v5.binary.impl.AtDoingBinaryBusinessServiceImpl;
import cn.acheng1314.trans.websoket.v5.binary.impl.AtsDoingBinaryBusinessServiceImpl;
import cn.acheng1314.trans.websoket.v5.binary.impl.RasrDoingBinaryBusinessServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

@Service
public class BinaryBusinessFactory {

    private final Map<ActionEnum, IDoingBinaryBusinessService> map = new HashMap<>();

    @Autowired
    private AsrDoingBinaryBusinessServiceImpl asr;

    @Autowired
    private AtDoingBinaryBusinessServiceImpl at;

    @Autowired
    private AtsDoingBinaryBusinessServiceImpl ats;

    @Autowired
    private RasrDoingBinaryBusinessServiceImpl rasr;

    @PostConstruct
    private void init() {
        map.put(ActionEnum.asr, asr);
        map.put(ActionEnum.ats, ats);
        map.put(ActionEnum.at, at);
        map.put(ActionEnum.rasr, rasr);
    }


    /**
     * 提供对外接口，实现外部调用
     */
    public IDoingBinaryBusinessService getService(ActionEnum action) {
        IDoingBinaryBusinessService service = map.get(action);
        if (null == service) throw new BusinessException("指令错误！");
        return service;
    }

}
