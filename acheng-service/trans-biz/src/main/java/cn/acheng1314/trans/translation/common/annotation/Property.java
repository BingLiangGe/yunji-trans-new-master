package cn.acheng1314.trans.translation.common.annotation;

import cn.acheng1314.trans.translation.translate.TranslatorService;

import java.lang.annotation.*;

/**
 * @Title: 限流访问注解
 * @Author: X-TAN
 * 该注解有参数针对性，是业务局部限流注解，仅支持实现{@link TranslatorService}的重写方法
 * 注解至其他方法上会出现{@link ClassCastException}
 * 注解的实现请查看{@link LimitPropertyInterceptor}
 * @Date: 2020/4/8 16:39
 */

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Property {

    /**
     * 限制只能获取多少份当前的渠道配置进行操作
     * 默认为-1，不限制流量，并且默认获取配置是获取缓存map中的第一个账号。
     *
     * @return
     */
    int limit() default -1;

}
