package acheng1314.cn.exceptions;

public class NotVipConfigException extends RuntimeException{

    public NotVipConfigException() {
    }

    public NotVipConfigException(String message) {
        super(message);
    }

    public NotVipConfigException(String message, Throwable cause) {
        super(message, cause);
    }

    public NotVipConfigException(Throwable cause) {
        super(cause);
    }

    public NotVipConfigException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
