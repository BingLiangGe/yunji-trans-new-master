package acheng1314.cn.exceptions;

/**
 * 次数不足异常
 */
public class NotEnoughTimesException extends RuntimeException {
    public NotEnoughTimesException(String message) {
        super(message);
    }

    public NotEnoughTimesException() {
    }

    public NotEnoughTimesException(String message, Throwable cause) {
        super(message, cause);
    }

    public NotEnoughTimesException(Throwable cause) {
        super(cause);
    }

    public NotEnoughTimesException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
