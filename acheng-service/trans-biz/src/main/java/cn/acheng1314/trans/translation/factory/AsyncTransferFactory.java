package cn.acheng1314.trans.translation.factory;

import cn.acheng1314.trans.translation.transfer.async.AsyncTransferService;
import cn.acheng1314.trans.translation.transfer.async.transfers.AliYunAsyncTransfer;
import cn.acheng1314.trans.translation.transfer.async.transfers.iflytek.IflytekAsyncTransfer;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/6/5 16:51
 */
@Component
public class AsyncTransferFactory {

    private final Map<TranslatorNameEnum, AsyncTransferService> map = new HashMap<>(1 << 2);

    @Autowired
    private IflytekAsyncTransfer iflytekAsyncTransfer;

    @Autowired
    private AliYunAsyncTransfer aliYunAsyncTransfer;

    @PostConstruct
    public void initTranslatorMap() {
        map.put(TranslatorNameEnum.IFLYTEK, iflytekAsyncTransfer);
        map.put(TranslatorNameEnum.ALIYUN, aliYunAsyncTransfer);
    }

    /**
     * 根据服务名获取服务
     *
     * @param name
     * @return
     */
    public AsyncTransferService getAsyncTransfer(TranslatorNameEnum name) {
        return map.get(name);
    }

}
