package acheng1314.cn.exceptions;

/**
 * @Title:
 * @Author: X-TAN
 * @Date: 2020/5/19 18:08
 */
public class ParamsException extends RuntimeException {
    public ParamsException() {
    }

    public ParamsException(String message) {
        super(message);
    }

    public ParamsException(String message, Throwable cause) {
        super(message, cause);
    }

    public ParamsException(Throwable cause) {
        super(cause);
    }

    public ParamsException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
