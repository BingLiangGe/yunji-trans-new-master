package cn.acheng1314.netty.autoconfigure;

import cn.acheng1314.netty.config.RsaConfig;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;

/**
 * @author fangjiawen
 * @date 2020/4/7 19:20
 * @Description: rsa配置文件自动加载
 */
public class RsaConfigAutoConfigure implements ApplicationContextAware {

    private static ApplicationContext context;

    @Override
    public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
        context = applicationContext;
    }

    /**
     * 获取applicationContext
     * @return
     */
    public static ApplicationContext getApplicationContext() {
        return context;
    }

    /**
     * 获取配置文件
     * @return
     */
    public static RsaConfig getRsaConfigParam() {
        return getApplicationContext().getBean(RsaConfig.class);
    }
}
