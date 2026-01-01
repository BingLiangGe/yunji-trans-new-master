package cn.acheng1314.trans.cache.listener.base;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * @Title: redis key正则匹配监听注解
 * @Author: X-TAN
 * @Date: 2020/3/16
 */
@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ListenPattern {

    String value();
}
