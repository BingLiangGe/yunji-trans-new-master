package acheng1314.cn.exceptions;

/**
 * 验证失败异常
 */
public class ValidFailedException extends RuntimeException {

    public ValidFailedException() {
    }

    public ValidFailedException(String message) {
        super(message);
    }

    public ValidFailedException(String message, Throwable cause) {
        super(message, cause);
    }

    public ValidFailedException(Throwable cause) {
        super(cause);
    }

    public ValidFailedException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
