package acheng1314.cn.exceptions;

/**
 * 无法使用会员服务异常
 */
public class CantUseVipException extends RuntimeException{
    public CantUseVipException() {
    }

    public CantUseVipException(String message) {
        super(message);
    }

    public CantUseVipException(String message, Throwable cause) {
        super(message, cause);
    }

    public CantUseVipException(Throwable cause) {
        super(cause);
    }

    public CantUseVipException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
