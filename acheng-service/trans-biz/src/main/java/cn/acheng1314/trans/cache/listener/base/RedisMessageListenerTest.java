package cn.acheng1314.trans.cache.listener.base;//package com.yunji.framework.listener;
//
//import org.springframework.stereotype.Service;
//
///**
// * @Title: redis key失效监听测试
// * @Author: X-TAN
// * @Date: 2020/3/16
// */
//@Service
//public class RedisMessageListenerTest {
//
//    /**
//     * 精确匹配监听
//     */
//    @Listen("translation:channels:tokens:MICROSOFT:key")
//    public void listen(String key) {
//        System.err.println("@Listen, key [" + key + "]失效了。。。。。。。。。。。");
//    }
//
//    /**
//     * 前缀匹配监听
//     */
//    @ListenPrefix("translation:channels:tokens:")
//    public void listenPrefix(String key) {
//        System.err.println("@ListenPrefix, key [" + key + "]失效了。。。。。。。。。。。");
//    }
//
//    /**
//     * 正则匹配监听
//     */
//    @ListenPattern("^translation:channels:tokens.*")
//    public void listenPattern(String key) {
//        System.err.println("@ListenPattern, key [" + key + "]失效了。。。。。。。。。。。");
//    }
//}
