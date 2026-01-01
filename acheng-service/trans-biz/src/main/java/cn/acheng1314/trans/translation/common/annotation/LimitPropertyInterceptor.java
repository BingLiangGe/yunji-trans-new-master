package cn.acheng1314.trans.translation.common.annotation;

import acheng1314.cn.exceptions.BusinessException;
import cn.acheng1314.trans.cache.ChannelAccountCache;
import cn.acheng1314.trans.translation.translate.TranslatorService;
import cn.acheng1314.trans.enums.TranslatorNameEnum;
import cn.acheng1314.trans.translation.common.lua.QueryChannelParamsLuaServer;
import cn.acheng1314.trans.translation.common.model.ChannelRequestModel;
import cn.acheng1314.trans.translation.common.model.ChannelRequestParamsModel;
import cn.acheng1314.trans.translation.common.model.params.ChannelParams;
import lombok.SneakyThrows;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * @Title: Limit注解拦截器
 * 该类使用AOP切入了{@link Property}注解方法的执行之前，与执行之后
 * {@link Around} 执行了拦截操作后，转换了指定了必须实现{@link TranslatorService}的重写方法的传入参数，故此该注解使用在其他方法上是无效的，并且还会出现{@link ClassCastException}
 * {@link After} 当请求结束后，需要减少请求数，因为请求已经完毕
 * @Author: X-TAN
 * @Date: 2020/4/8 16:45
 */
@Aspect
@Component
public class LimitPropertyInterceptor {

    @Autowired
    private QueryChannelParamsLuaServer queryChannelParamsLuaServer;

    @Autowired
    private ChannelAccountCache channelAccountCache;

    @Pointcut("@annotation(cn.acheng1314.trans.translation.common.annotation.Property)")
    public void limit() {
    }

    /**
     * before抛出异常无法阻断主线程方法的执行，只能使用环绕增强方式来中断请求
     * 拦截切入
     *
     * @param joinPoint
     */
    @SneakyThrows
    @Around("limit()")
    public Object around(ProceedingJoinPoint joinPoint) {
        // 获取请求参数
        ChannelRequestModel request = (ChannelRequestModel) joinPoint.getArgs()[0];
        //获取切入方法通过方法得到注解的限流值
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        // 获取方法限流值
        int limit = signature.getMethod().getAnnotation(Property.class).limit();
        //获得配置参数
        ChannelParams params = getChannelParamsByLimit(limit, request);
        // 修改接口传入的配置参数
        ChannelRequestParamsModel requestParams = (ChannelRequestParamsModel) joinPoint.getArgs()[1];
        requestParams.setParams(params);
        return joinPoint.proceed();
    }

    /**
     * 是否限流取配置
     *
     * @param limit   -1表示不限流 {@link Property}
     * @param request
     * @return
     */
    private ChannelParams getChannelParamsByLimit(int limit, ChannelRequestModel request) {
        return limit == -1 ?
                //直接获取一份配置参数
                Optional.ofNullable(channelAccountCache.defaultChannelParams(request.getTranslatorName(), request.getTranslationMode()))
                        .orElseThrow(() -> new BusinessException("翻译者：" + request.getTranslatorName() + "不存在配置参数")) :
                //走lua脚本的方式控制参数配置限流获取
                Optional.ofNullable(queryChannelParamsLuaServer.getChannelParams(request.getTranslatorName(), request.getTranslationMode(), limit))
                        .orElseGet(() -> sendMessageBySystem(request.getTranslatorName()));
    }

    /**
     * 1.判断渠道请求配置参数是否为空
     * 2.自动排查redis是数据丢失还是渠道已满
     * 3.关闭渠道访问，发送邮件通知
     * 如果该翻译者服务是因为请求被打满,发送一条系统消息
     * 发送邮件或者短信通知运营人员，需要扩展账号，填充请求容量
     */
    private ChannelParams sendMessageBySystem(TranslatorNameEnum translatorName) {
//        new Thread(() -> {
//            // 降低权重列表中渠道的权重，定时会向redis发送一个权重调节的请求。调节要点1.已满，2.关闭，3.接口稳定程度，接口响应速度）
//            // 尝试获取其他服务参数是否正常，便于判断是redis数据丢失了，还是确定为渠道账号限流满了
//            // 发送邮件
//        }).start();
        throw new BusinessException("翻译者：" + translatorName + "，所有配置参数使用量率已达到最大请求量，请及时增加配置！");
    }

    /**
     * 结束拦截减少1个请求数
     *
     * @param joinPoint
     */
    @After("limit()")
    public void after(JoinPoint joinPoint) {
        //如果是不限流的配置则不再进行下面的操作
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        //获取注解上的限流数量
        int limit = signature.getMethod().getAnnotation(Property.class).limit();
        //如果是非限流，则无需执行该操作
        if (limit == -1) return;
        //获取请求参数
        ChannelRequestModel request = (ChannelRequestModel) joinPoint.getArgs()[0];
        //获取请求的配置参数
        ChannelRequestParamsModel channelParams = (ChannelRequestParamsModel) joinPoint.getArgs()[1];
        //该账号请求数-1
        Optional.ofNullable(channelParams.getParams())
                .ifPresent(params -> channelAccountCache.requestDecrement(request.getTranslatorName(), request.getTranslationMode(), channelParams.getParams().getId()));
    }
}
