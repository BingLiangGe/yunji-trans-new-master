package cn.acheng1314.trans.cache.listener.base;

import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.reflect.MethodUtils;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.ListableBeanFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotationUtils;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.*;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * @Title: redis key失效监听处理器
 * @Author: X-TAN
 * @Date: 2020/3/16
 */
@Slf4j
@Configuration
public class RedisMessageListenerHandler implements MessageListener, InitializingBean, Ordered {

    private static final int ORDER = -1;

    private final ListableBeanFactory beanFactory;

    private Collection<KeyMatchedRedisMessageListener> listeners;

    public RedisMessageListenerHandler(ListableBeanFactory beanFactory) {
        this.beanFactory = beanFactory;
    }

    /**
     * 创建消息监听容器
     */
    @Bean
    public RedisMessageListenerContainer redisMessageListenerContainer(LettuceConnectionFactory factory) {
        RedisMessageListenerContainer redisMessageListenerContainer = new RedisMessageListenerContainer();
        redisMessageListenerContainer.setConnectionFactory(factory);
        final String pattern = "__keyevent@%d__:expired";
        redisMessageListenerContainer.addMessageListener(this, new PatternTopic(String.format(pattern, factory.getDatabase())));
        return redisMessageListenerContainer;
    }

    @Override
    public void afterPropertiesSet() {
        this.listeners = new ArrayList<>();
        final Map<String, RedisMessageListener> messageListenerBeanMap = beanFactory.getBeansOfType(RedisMessageListener.class);
        this.listeners.addAll(wrapListeners(messageListenerBeanMap.values()));
        final String[] beanNames = BeanFactoryUtils.beanNamesIncludingAncestors(beanFactory);

        MultiValueMap<Class<?>, String> beanTypeMap = new LinkedMultiValueMap<>();
        Stream.of(beanNames).forEach(beanName -> {
            final Class<?> type = beanFactory.getType(beanName);
            beanTypeMap.add(type, beanName);
        });
        beanTypeMap.forEach((beanType, beanNameList) -> {
            final List<Method> methods = findListenedMethods(beanType);
            if (methods.size() > 0) {
                beanNameList.forEach(beanName -> {
                    final Object bean = beanFactory.getBean(beanName);
                    listeners.addAll(toListeners(bean, methods));
                });
            }
        });
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        final String expiredKey = message.toString();
        listeners.forEach(listener -> {
            if (listener.match(expiredKey)) {
                listener.setExpiredKey(expiredKey);
                listener.onMessage();
            }
        });
    }

    @Override
    public int getOrder() {
        return ORDER;
    }

    private List<Method> findListenedMethods(Class<?> beanType) {
        List<Method> methodList = new LinkedList<>();
        final Method[] listenMethods = MethodUtils.getMethodsWithAnnotation(beanType, Listen.class);
        final Method[] listenPrefixMethods = MethodUtils.getMethodsWithAnnotation(beanType, ListenPrefix.class);
        final Method[] listenPatternMethods = MethodUtils.getMethodsWithAnnotation(beanType, ListenPattern.class);
        Stream.of(listenMethods, listenPrefixMethods, listenPatternMethods).flatMap(Stream::of)
                .forEach(method -> {
                    final int modifiers = method.getModifiers();
                    if (Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers)) {
                        final int parameterCount = method.getParameterCount();
                        if (parameterCount > 1) {
                            throw new IllegalStateException("listen method arguments must less than equal one!");
                        }
                        if (Modifier.isProtected(modifiers)) {
                            method.setAccessible(true);
                        }
                        methodList.add(method);
                    }
                });
        return methodList;
    }

    private Collection<KeyMatchedRedisMessageListener> wrapListeners(Collection<RedisMessageListener> listeners) {
        return listeners.stream().map(listener -> new KeyMatchedRedisMessageListener() {

            @Override
            boolean match(String key) {
                return Objects.equals(this.getExpiredKey(), key);
            }

            @Override
            public String getExpiredKey() {
                return listener.getExpiredKey();
            }

            @Override
            public void onMessage() {
                listener.onMessage();
            }
        }).collect(Collectors.toList());
    }

    private Collection<KeyMatchedRedisMessageListener> toListeners(Object bean, List<Method> methods) {
        final List<KeyMatchedRedisMessageListener> listenerList = methods.stream().map(method -> {
            final Listen listen = AnnotationUtils.getAnnotation(method, Listen.class);
            if (listen != null) {
                return new KeyMatchedRedisMessageListener() {

                    @Override
                    boolean match(String key) {
                        return Objects.equals(getExpiredKey(), key);
                    }

                    @Override
                    public String getExpiredKey() {
                        return listen.value();
                    }

                    @Override
                    public void onMessage() {
                        invokeListenMethod(bean, method, getExpiredKey());
                    }
                };
            }
            final ListenPrefix listenPrefix = AnnotationUtils.getAnnotation(method, ListenPrefix.class);
            if (listenPrefix != null) {
                return new ListenPrefixRedisMessageListener() {
                    @Override
                    String getPrefix() {
                        return listenPrefix.value();
                    }

                    @Override
                    public void onMessage() {
                        invokeListenMethod(bean, method, getExpiredKey());
                    }
                };
            }
            final ListenPattern listenPattern = AnnotationUtils.getAnnotation(method, ListenPattern.class);
            if (listenPattern != null) {
                return new ListenPatternRedisMessageListener() {
                    @Override
                    String getPattern() {
                        return listenPattern.value();
                    }

                    @Override
                    public void onMessage() {
                        invokeListenMethod(bean, method, getExpiredKey());
                    }
                };
            }
            return null;
        }).collect(Collectors.toList());
        listenerList.removeAll(Collections.singletonList(null));
        return listenerList;
    }

    private void invokeListenMethod(Object bean, Method method, String expiredKey) {
        try {
            final int parameterCount = method.getParameterCount();
            if (parameterCount == 1) {
                final Class<?> parameterType = method.getParameterTypes()[0];
                if (parameterType.equals(String.class)) {
                    method.invoke(bean, expiredKey);
                }
            } else {
                method.invoke(bean);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            log.error(String.format("Fail to invoke redis key expired method %s.%s",
                    bean.getClass().getName(), method.getName()), e);
        }
    }

    private abstract static class KeyMatchedRedisMessageListener implements RedisMessageListener {

        private String expiredKey;

        abstract boolean match(String key);

        @Override
        public String getExpiredKey() {
            return expiredKey;
        }

        void setExpiredKey(String expiredKey) {
            this.expiredKey = expiredKey;
        }
    }

    private abstract static class ListenPrefixRedisMessageListener extends KeyMatchedRedisMessageListener {

        abstract String getPrefix();

        @Override
        boolean match(String key) {
            final String prefix = getPrefix();
            if (key != null && prefix != null) {
                return key.startsWith(prefix);
            }
            return false;
        }

    }

    private abstract static class ListenPatternRedisMessageListener extends KeyMatchedRedisMessageListener {

        abstract String getPattern();

        @Override
        boolean match(String key) {
            final String pattern = getPattern();
            if (key != null && pattern != null) {
                return Pattern.matches(pattern, key);
            }
            return false;
        }
    }

}
