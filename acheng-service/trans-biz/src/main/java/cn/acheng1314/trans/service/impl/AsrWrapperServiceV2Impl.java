package cn.acheng1314.trans.service.impl;

import cn.acheng1314.trans.service.IAsrWrapService;
import com.google.common.cache.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import javax.annotation.PostConstruct;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

/**
 * 翻译包装服务第二版
 */
@Slf4j
@Service
public class AsrWrapperServiceV2Impl implements IAsrWrapService, RemovalListener<String, List<byte[]>> {

    /**
     * asr的核心缓存，防止多消息并发冲突
     */
    private LoadingCache<String, List<byte[]>> asrDataMap;

    @PostConstruct
    private void init() {
        //使用过后 过10秒删除
        asrDataMap = CacheBuilder.newBuilder()
                .maximumSize(2048)
                .expireAfterAccess(10, TimeUnit.SECONDS)
                .removalListener(this)
                .build(new CacheLoader<String, List<byte[]>>() {
                    @Override
                    public List<byte[]> load(String key) throws Exception {
                        return new ArrayList<>();
                    }
                });
    }


    @Override
    public void clear(String sessionId) {
        asrDataMap.invalidate(sessionId);
    }

    @Override
    public void ready(String sessionId) {
//        asrDataMap.computeIfAbsent(sessionId, new Function<String, List<byte[]>>() {
//            @Override
//            public List<byte[]> apply(String k) {
//                return new ArrayList<>();
//            }
//        });

        asrDataMap.refresh(sessionId);
    }

    @Override
    public List<byte[]> get(String sessionId) {
        return asrDataMap.getIfPresent(sessionId);
    }

    @Override
    public void put(String sessionId, byte[] data) {
        List<byte[]> bytes = asrDataMap.getIfPresent(sessionId);
        if (null == bytes) {
            bytes = new ArrayList<>();
        }
        bytes.add(data);
        asrDataMap.put(sessionId, bytes);
    }

    @Override
    public byte[] readData(String sessionId) {
        List<byte[]> asrData = asrDataMap.getIfPresent(sessionId);
        if (CollectionUtils.isEmpty(asrData)) {
            return null;
        }
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        try {
            for (byte[] asrDatum : asrData) {
                out.write(asrDatum);
            }
            byte[] array = out.toByteArray();
            out.flush();
            out.close();
            return array;
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            try {
                out.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    @Override
    public void onRemoval(RemovalNotification<String, List<byte[]>> notification) {
    }

    public static void main(String[] args) {
        LoadingCache<String, List<String>> asrDataMap = CacheBuilder.newBuilder()
                .maximumSize(2048)
                .expireAfterAccess(3, TimeUnit.MINUTES)
                .removalListener((RemovalListener<String, List<String>>) notification -> {
                    log.info("输出打印缓存过期日志：{}", notification.getKey());
                })
                .build(new CacheLoader<String, List<String>>() {
                    @Override
                    public List<String> load(String key) throws Exception {
                        return new ArrayList<>();
                    }
                });

        asrDataMap.refresh("11111");
        log.info("长度：{}", asrDataMap.size());
        for (Map.Entry<String, List<String>> stringListEntry : asrDataMap.asMap().entrySet()) {
            log.info("打印：{}->{}", stringListEntry.getKey(), stringListEntry.getValue());
        }


    }
}
