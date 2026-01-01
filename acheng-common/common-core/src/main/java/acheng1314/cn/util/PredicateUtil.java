package acheng1314.cn.util;

import acheng1314.cn.exceptions.ValidFailedException;
import com.netflix.config.validation.ValidationException;
import lombok.SneakyThrows;

import java.util.Arrays;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;


public class PredicateUtil {

    public static <T> void doIfContinue(T t, Predicate<T> predicate, Consumer<T> consumer) {
        if (t != null) {
            if (predicate.test(t)) {
                consumer.accept(t);
            }
        }
    }

    /**
     * 检查某对象是否符合该特征，满足做 consumer 不满足抛出异常
     *
     * @param t         需要检查的对象
     * @param predicate 需要检查的对象的断言实体
     * @param errorMsg  错误信息
     * @param consumer  断言满足后做的事情
     * @param <T>
     */
    @SneakyThrows
    public static <T> void doIfContinueOrException(T t, Predicate<T> predicate, String errorMsg, Consumer<T> consumer) {
        if (t != null) {
            if (predicate.test(t)) {
                consumer.accept(t);
            } else {
                throw new ValidationException(errorMsg);
            }
        }
    }

    /**
     * 检查某对象是否符合该特征，满足做 consumer 不满足抛出指定异常
     *
     * @param t         需要检查的对象
     * @param predicate 需要检查的对象的断言实体
     * @param errorMsg  错误信息
     * @param consumer  断言满足后做的事情
     * @param <T>
     */
    @SneakyThrows
    public static <T, E extends Throwable> void doIfContinueOrOneException(T t, Predicate<T> predicate, String errorMsg, Class<E> exceptionClass, Consumer<T> consumer) {
        if (t != null) {
            if (predicate.test(t)) {
                consumer.accept(t);
            } else {
                Throwable exception = exceptionClass.newInstance();
                exception.initCause(new Throwable(errorMsg));
                throw exception;
            }
        }
    }


    public static <T> void doIfElse(T t, Predicate<T> predicate, Consumer<T> consumer, Consumer<T> consumer2) {
        if (t != null) {
            if (predicate.test(t)) {
                consumer.accept(t);
            } else {
                consumer2.accept(t);
            }
        }
    }

    @SafeVarargs
    public static <T> boolean doIf(T t, Predicate<T>... predicates) {
        return t != null && Arrays.stream(predicates).allMatch(predicate -> predicate.test(t));
    }


    @SafeVarargs
    public static <T> void doIfAnd(T t, Consumer<T> consumer2, Predicate<T>... predicates) {
        if (t != null && Arrays.stream(predicates).allMatch(predicate -> predicate.test(t))) {
            consumer2.accept(t);
        }
    }

    public static void main(String[] args) {
        Integer aaa = 1;
        PredicateUtil.doIfContinueOrOneException(aaa, Objects::isNull, "不为空", ValidFailedException.class, a -> {

        });
    }
}
