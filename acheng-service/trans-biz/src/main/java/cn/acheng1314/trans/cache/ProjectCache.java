package cn.acheng1314.trans.cache;

import cn.acheng1314.trans.cache.listener.PropertyExpiredListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.annotation.Configuration;

/**
 * @Title: 翻译服务源初始缓存数据
 * @Author: X-TAN
 * @Date: 2020/4/10 12:39
 */
@Slf4j
@Configuration
public class ProjectCache implements ApplicationListener<ApplicationStartedEvent> {

    @Autowired
    private ChannelWeightCache weightCache;

    @Autowired
    private ChannelAccountCache accountCache;

    @Autowired
    private ChannelCache channelCache;

    @Autowired
    private ChannelASRWarmUpDataCache channelAsrWarmUpDataCache;

    @Autowired
    private ChannelASRPreheatTimeCache channelASRPreheatTimeCache;

    @Autowired
    private ChannelDeviceRegionCache channelDeviceRegionCache;

    @Autowired
    private DefaultElectionEnabledCache defaultElectionEnabledCache;

    @Autowired
    private RealTimeTransferCache realTimeTransferCache;

    @Autowired
    private PropertyExpiredListener propertyExpiredListener;

    @Autowired
    private WebSocketServerCache webSocketServerCache;

    @Autowired
    private IpRecordCache ipRecordCache;

    public void refresh() {
        localProjectInit();
        remoteProjectInit();
    }

    /**
     * 本项目就能加载的缓存
     */
    private void localProjectInit() {
        /**
         *Core Cache
         */
        channelCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>channel is Loaded.<<<<<<<<<<<<<<<<<<<<");
        accountCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>ChannelsAccountsCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
        weightCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>ChannelsWeightCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
        channelAsrWarmUpDataCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>ChannelASRWarmUpDataCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
        channelASRPreheatTimeCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>ChannelASRPreheatTimeCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
        defaultElectionEnabledCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>DefaultElectionEnabledCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
        realTimeTransferCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>realTimeTransferCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
        webSocketServerCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>webSocketServerCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
        /**
         *Listener Cache
         */
        propertyExpiredListener.init();
        log.info(">>>>>>>>>>>>>>>>>>>>PropertyExpiredListener is Loaded.<<<<<<<<<<<<<<<<<<<<");

        ipRecordCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>IpRecordCache is Loaded.<<<<<<<<<<<<<<<<<<<<");

    }

    /**
     * 需要调用远程接口才能加载的缓存
     */
    private void remoteProjectInit() {
        channelDeviceRegionCache.init();
        log.info(">>>>>>>>>>>>>>>>>>>>ChannelDeviceRegionCache is Loaded.<<<<<<<<<<<<<<<<<<<<");
    }

    /**
     * 项目启动完成添加缓存
     *
     * @param applicationStartedEvent
     */
    @Override
    public void onApplicationEvent(ApplicationStartedEvent applicationStartedEvent) {
        /**
         *Local Project Cache
         */
        localProjectInit();
        /**
         *Remote Project Cache,项目启动完成进行远程缓存数据加载
         */
        //new Thread(this::remoteProjectInit).start();
    }
}
